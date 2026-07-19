package com.notix.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import java.util.concurrent.ThreadPoolExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig {

  @Bean(name = "notificationExecutor")
  public Executor notificationExecutor() {

    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);
    executor.setMaxPoolSize(4);
    executor.setQueueCapacity(5);

    executor.setRejectedExecutionHandler(
      new ThreadPoolExecutor.CallerRunsPolicy()
    );
    
    executor.setThreadNamePrefix("notification-thread-");

    executor.initialize();
    return executor;
  }
}