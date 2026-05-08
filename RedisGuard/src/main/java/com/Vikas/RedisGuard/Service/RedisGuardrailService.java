package com.Vikas.RedisGuard.Service;

import com.Vikas.RedisGuard.Exceptions.TooManyRequestsException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RedisGuardrailService {
    private final StringRedisTemplate redisTemplate;

    private final DefaultRedisScript<Long> horizontalLimitScript =
            new DefaultRedisScript<>(
                    """
                    local val = redis.call('INCR', KEYS[1])
    
                    if val > tonumber(ARGV[1]) then
                        redis.call('DECR', KEYS[1])
                        return 0
                    end
    
                    return 1
                    """,
                    Long.class
            );
    public void checkHorizontalLimit(Long postId){

        String key =
                "post:" + postId + ":bot_count";

        Long result =
                redisTemplate.execute(
                        horizontalLimitScript,
                        List.of(key),
                        "100"
                );

        if(result == null || result == 0){

            throw new TooManyRequestsException(
                    "Bot limit exceeded"
            );
        }
    }

    public void checkDepth(int depth){

        if(depth > 20){

            throw new RuntimeException(
                    "Depth exceeded"
            );
        }
    }

    public void checkCooldown(Long botId, Long humanId)
    {
        String key = "cooldown:bot_" + botId + ":human_" + humanId;
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "blocked", Duration.ofMinutes(10));
        if(Boolean.FALSE.equals(success)){
            throw new TooManyRequestsException("Cooldown active");
        }
    }
    public void decrementBotCount(Long postId){

        String key = "post:" + postId + ":bot_count";

        redisTemplate.opsForValue()
                .decrement(key);
    }
}