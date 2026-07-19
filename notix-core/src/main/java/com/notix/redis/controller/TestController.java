package com.notix.redis.controller;

import org.springframework.web.bind.annotation.*;
import com.notix.redis.service.RateLimitService;

@RestController
@RequestMapping("/test")
public class TestController {
  private final RateLimitService rateLimitService;

  public TestController(
          RateLimitService rateLimitService
  ) {
    this.rateLimitService = rateLimitService;
  }

  @GetMapping("/limit")
  public String testLimit() {
    boolean allowed =
            rateLimitService.allowRequest(
                          "libin"
            );
          
        if(!allowed) {
              return "Rate limit exceeded";
        }

        return "Request Allowed";
  }
}