package com.Vikas.RedisGuard.Schedular;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class NotificationScheduler {

        private final StringRedisTemplate redisTemplate;
        @Scheduled(fixedRate = 300000)
        public void processNotifications(){
            // get all pending notification keys
            Set<String> keys = redisTemplate.keys("user:*:pending_notifs");
            // no pending notifications
            if(keys == null || keys.isEmpty()){
                return;
            }
            // process each user notification queue
            for(String key : keys){

                List<String> notifications = new ArrayList<>();
                String notif;
                // POP all notifications one by one
                while((notif = redisTemplate.opsForList().leftPop(key)) != null)
                {
                    notifications.add(notif);
                }
                // summarize
                if(!notifications.isEmpty())
                {
                    String firstBotMessage =notifications.get(0);
                    int others = notifications.size() - 1;

                    System.out.println("Summarized Push Notification: "
                                    + firstBotMessage
                                    + " and "
                                    + others
                                    + " others interacted with your posts."
                    );
                }
            }
        }
    }

