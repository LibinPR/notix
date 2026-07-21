package com.notix.redis.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

@Service
public class RedisLockService {
  private final StringRedisTemplate redisTemplate;
  private final RedisScript<Long> releaseLockScript;

  public RedisLockService(
            StringRedisTemplate redisTemplate,
            RedisScript<Long> releaseLockScript) 
        {
        this.redisTemplate = redisTemplate;
        this.releaseLockScript = releaseLockScript;
    }

  public boolean acquireLock(
    String lockName,
    String workerId,
    Duration ttl
  ) {
      Boolean acquired = redisTemplate.opsForValue()
            .setIfAbsent(lockName, workerId, ttl);

    return Boolean.TRUE.equals(acquired);  //Boolean Object Wrapper used not usual primitive one - SAFE for null - Mature Code practise
  }

  public boolean releaseLock(
      String lockName,
      String workerId
  ) {
      Long result = redisTemplate.execute(
              releaseLockScript,
              Collections.singletonList(lockName),
              workerId
      );

      return Long.valueOf(1).equals(result);
  }
}
