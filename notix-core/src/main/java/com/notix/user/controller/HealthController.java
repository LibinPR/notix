package com.notix.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.notix.user.service.HealthService;

@RestController
public class HealthController{

  private final HealthService healthService;

  public HealthController(HealthService healthService) {
    this.healthService = healthService;
  }

    @GetMapping("/health")
    public String health(){
      return healthService.getHealthStatus();
    }
}