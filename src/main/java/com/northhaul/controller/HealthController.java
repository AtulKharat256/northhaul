package com.northhaul.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of(
            "status", "UP",
            "app", "NorthHaul Freight Logistics",
            "version", "1.0"
        );
    }

    @GetMapping("/api/health/hash")
    public String getHash() {
        return new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("root123");
    }
}
