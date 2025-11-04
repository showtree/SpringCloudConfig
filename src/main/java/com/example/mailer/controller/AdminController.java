package com.example.mailer.controller;

import com.example.mailer.service.RateLimitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    
    @Autowired
    private RateLimitService rateLimitService;
    
    @PostMapping("/rate-limits/reset")
    public ResponseEntity<Map<String, String>> resetRateLimits() {
        rateLimitService.resetRateLimits();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Rate limits reset successfully");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("application", "Spring Boot Mailer");
        status.put("version", "1.0.0");
        return ResponseEntity.ok(status);
    }
}