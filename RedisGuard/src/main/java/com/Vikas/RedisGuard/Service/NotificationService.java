package com.Vikas.RedisGuard.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final StringRedisTemplate redisTemplate;

    public void handleNotification(
            Long userId,
            String message){

        String cooldownKey =
                "notif:user:" + userId;

        Boolean exists =
                redisTemplate.hasKey(cooldownKey);

        if(Boolean.TRUE.equals(exists)){

            String listKey =
                    "user:" + userId + ":pending_notifs";

            redisTemplate.opsForList()
                    .rightPush(listKey, message);

            System.out.println(
                    "Notification added to batch"
            );

        }else{

            System.out.println(
                    "Push Notification Sent To User"
            );

            redisTemplate.opsForValue()
                    .set(
                            cooldownKey,
                            "sent",
                            Duration.ofMinutes(15)
                    );
        }
    }
}