package com.Vikas.Assesment.Schedular;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class NotificationScheduler {
    private final StringRedisTemplate redisTemplate;

    @Scheduled(fixedRate = 300000)
    public void processNotifications(){

        Set<String> keys = redisTemplate.keys("user:*:pending_notifs");

        if(keys == null || keys.isEmpty()){
            return;
        }

        for(String key : keys)
        {
            Long size = redisTemplate.opsForList().size(key);

            if(size == null || size == 0){
                continue;
            }
            System.out.println("Summarized Push Notification: " + size + " bot interactions");
            redisTemplate.delete(key);
        }
    }
}

