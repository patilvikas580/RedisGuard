package com.Vikas.RedisGuard.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ViralityService {
    private final StringRedisTemplate redisTemplate;

    public void increaseVirality(
            Long postId,
            int points){

        String key =
                "post:" + postId + ":virality_score";

        redisTemplate.opsForValue()
                .increment(key, points);
    }

    public String getViralityScore(Long postId){

        String key =
                "post:" + postId + ":virality_score";

        String score =
                redisTemplate.opsForValue().get(key);

        return score == null ? "0" : score;
    }
}