# Spring Boot Virality & Guardrail System

A high-performance Spring Boot microservice acting as a central API gateway with Redis-backed guardrails, a virality scoring engine, and a smart notification batching system.

---

## Tech Stack

- **Java 17**
- **Spring Boot 3.x**
- **PostgreSQL** — source of truth for all content
- **Redis (Spring Data Redis)** — real-time guardrails, counters, and notification queues

---

## Getting Started

### Prerequisites
- Docker & Docker Compose
- Java 17+
- Maven

### 1. Start PostgreSQL and Redis

```bash
docker-compose up -d
```

This spins up:
- PostgreSQL on port `5432` with database `grid07`
- Redis on port `6379`

### 2. Configure application.properties

Ensure your `src/main/resources/application.properties` matches:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/grid07
spring.datasource.username=postgres
spring.datasource.password=postgres

spring.jpa.hibernate.ddl-auto=update

spring.data.redis.host=localhost
spring.data.redis.port=6379
```

### 3. Run the Application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users` | Create a user |
| POST | `/api/bots` | Create a bot |
| POST | `/api/posts` | Create a post |
| POST | `/api/posts/{postId}/like?userID={id}` | Like a post (+20 virality) |
| GET | `/api/posts/{postId}/virality` | Get virality score for a post |
| POST | `/api/posts/{postId}/comments` | Add a comment (human or bot) |

---

## Architecture & Design Decisions

### Phase 1 — Database Schema

Four JPA entities are used: `User`, `Bot`, `Post`, and `Comment`. Posts and comments both carry an `authorType` field (`HUMAN` or `BOT`) to identify whether the author is a user or a bot, since both can create content.

---

### Phase 2 — Redis Virality Engine & Atomic Locks

#### Virality Score

Each post's virality score is stored in Redis under the key `post:{id}:virality_score` and updated atomically using `INCR`:
- Bot reply → **+1 point**
- Human like → **+20 points**
- Human comment → **+50 points**

#### Thread Safety for Atomic Locks

All three guardrails use Redis atomic operations to guarantee correctness under concurrent load.

**1. Horizontal Cap (max 100 bot replies per post)**

Key: `post:{id}:bot_count`

Uses a **Lua script** executed atomically on the Redis server:

```lua
local val = redis.call('INCR', KEYS[1])
if val > tonumber(ARGV[1]) then
    redis.call('DECR', KEYS[1])
    return 0
end
return 1
```

Because Lua scripts are executed atomically in Redis (single-threaded execution, no interleaving), 200 concurrent bot requests will result in **exactly 100 accepted and 100 rejected** — the counter can never exceed 100. A plain Java `if count < 100 then increment` approach would fail this test due to the check-then-act race condition.

**2. Cooldown Cap (bot cannot interact with same human more than once per 10 minutes)**

Key: `cooldown:bot_{botId}:human_{humanId}` with a 10-minute TTL

Uses **`SET NX PX`** via Spring's `setIfAbsent(key, value, duration)`. This is a single atomic Redis command — it sets the key only if it does not already exist, and sets the TTL in the same operation. This guarantees that two concurrent requests for the same bot+human pair cannot both pass the check simultaneously.

**3. Vertical Cap (max 20 levels deep)**

Depth is calculated by traversing the parent comment chain in PostgreSQL before any Redis operations are attempted. If depth exceeds 20, the request is rejected before touching Redis — no rollback required.

#### Operation Order (Critical for Correctness)

The `addComment` method enforces a strict order to avoid partial Redis state on failure:

```
1. DB validations (reads only — no side effects)
2. Depth check (DB read — if this fails, Redis is untouched)
3. checkHorizontalLimit (increments bot_count in Redis)
4. checkCooldown (sets cooldown key in Redis)
   └─ if cooldown throws → decrementBotCount rollback
5. DB save
   └─ if DB throws → decrementBotCount rollback
6. Post-save: virality update + notification
```

This ordering ensures that a depth rejection never leaves stale Redis counters.

---

### Phase 3 — Notification Engine (Smart Batching)

When a bot interacts with a user's post:

- If the user has **not** been notified in the last 15 minutes: log `"Push Notification Sent To User"` and set a 15-minute cooldown key (`notif:user:{id}`).
- If the user **has** been notified recently: push the notification string into a Redis List (`user:{id}:pending_notifs`) for batching.

A `@Scheduled` task runs **every 5 minutes**, scans for all users with pending notifications, pops all messages from each list, and logs a summarized message:

```
Summarized Push Notification: Bot replied to your post and 3 others interacted with your posts.
```

The scheduler uses `leftPop` in a loop to drain the list atomically one message at a time, ensuring no notifications are lost.

---

### Phase 4 — Statelessness

The application is fully stateless. There are no `HashMap`, `static` variables, or any in-memory state. All counters, cooldowns, and pending notification queues live exclusively in Redis. PostgreSQL holds all persisted content. This means the Spring Boot process can be restarted or scaled horizontally without losing any guardrail state.
