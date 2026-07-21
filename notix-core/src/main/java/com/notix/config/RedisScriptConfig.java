package com.notix.config;

import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisScriptConfig {
  
  @Bean
  public RedisScript<Long> releaseLockScript() {

    DefaultRedisScript<Long> script = new DefaultRedisScript<>();

    script.setLocation(
          new ClassPathResource("scripts/release-lock.lua")
    );

    script.setResultType(Long.class);
    return script;
  }
}
