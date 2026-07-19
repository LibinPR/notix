package com.notix.user.service;

import org.springframework.stereotype.Service;

@Service
public class HealthService {
    public String getHealthStatus() {
        return "NotiX backend is healthy!";
    }
}
