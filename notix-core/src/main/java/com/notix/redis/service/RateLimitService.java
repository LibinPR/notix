package com.notix.redis.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct; //remove later
import java.time.Duration;

@Service
public class RateLimitService {

  private final StringRedisTemplate redisTemplate;

  public RateLimitService(
            StringRedisTemplate redisTemplate
  ) {
      this.redisTemplate = redisTemplate;
  }

  //testing redis - remove later
  // @PostConstruct
  // public void testRedis() {

  //   redisTemplate.opsForValue()
  //             .set("hello" , "notix");

  //   String value =
  //         redisTemplate.opsForValue()
  //                   .get("hello");

  //   System.out.println(value);
  // }

  public boolean allowRequest(
            String clientId
  ) {
    String key = "rate_limit:" + clientId;

    Long count = redisTemplate.opsForValue()
                          .increment(key);

    if(count == 1) {
      redisTemplate.expire(
              key,
              Duration.ofMinutes(1)
      );
    }

    return count <= 5;
  }

  // @PostConstruct
  // public void testRateLimit() {
  //   for(int i=1 ; i<=7 ; i++) {
  //     boolean allowed = allowRequest("libin");

  //     System.out.println(
  //             "Request"
  //             + i
  //             + " : "
  //             + allowed
  //     );
  //   }
  // }
}
