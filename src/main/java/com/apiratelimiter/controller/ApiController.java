package com.apiratelimiter.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Main API controller demonstrating rate limiting functionality.
 * Provides various endpoints with different rate limiting configurations.
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    /**
     * Public endpoint with higher rate limits.
     */
    @GetMapping("/public")
    public ResponseEntity<Map<String, Object>> publicEndpoint() {
        log.info("Public endpoint accessed");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Public endpoint - Higher rate limits");
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Premium endpoint with even higher rate limits.
     */
    @GetMapping("/premium")
    public ResponseEntity<Map<String, Object>> premiumEndpoint() {
        log.info("Premium endpoint accessed");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Premium endpoint - Highest rate limits");
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Default endpoint with standard rate limits.
     */
    @GetMapping("/default")
    public ResponseEntity<Map<String, Object>> defaultEndpoint() {
        log.info("Default endpoint accessed");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Default endpoint - Standard rate limits");
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * POST endpoint for testing rate limiting with different HTTP methods.
     */
    @PostMapping("/data")
    public ResponseEntity<Map<String, Object>> postData(@RequestBody Map<String, Object> data) {
        log.info("POST endpoint accessed with data: {}", data);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Data received successfully");
        response.put("receivedData", data);
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * PUT endpoint for testing rate limiting with different HTTP methods.
     */
    @PutMapping("/data/{id}")
    public ResponseEntity<Map<String, Object>> updateData(@PathVariable String id, 
                                                         @RequestBody Map<String, Object> data) {
        log.info("PUT endpoint accessed for id: {} with data: {}", id, data);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Data updated successfully");
        response.put("id", id);
        response.put("updatedData", data);
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * DELETE endpoint for testing rate limiting with different HTTP methods.
     */
    @DeleteMapping("/data/{id}")
    public ResponseEntity<Map<String, Object>> deleteData(@PathVariable String id) {
        log.info("DELETE endpoint accessed for id: {}", id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Data deleted successfully");
        response.put("id", id);
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint (excluded from rate limiting).
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now());
        response.put("service", "API Rate Limiter");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Metrics endpoint (excluded from rate limiting).
     */
    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> metrics() {
        Map<String, Object> response = new HashMap<>();
        response.put("uptime", System.currentTimeMillis());
        response.put("timestamp", LocalDateTime.now());
        response.put("version", "1.0.0");
        
        return ResponseEntity.ok(response);
    }

    /**
     * User Tier 1 endpoint - 3 requests per second.
     */
    @GetMapping("/user-tier1")
    public ResponseEntity<Map<String, Object>> userTier1Endpoint() {
        log.info("User Tier 1 endpoint accessed");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User Tier 1 - 3 requests per second");
        response.put("rateLimit", "3 req/sec, 180 req/min, 3000 req/hour, 30000 req/day");
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * User Tier 2 endpoint - 5 requests per second.
     */
    @GetMapping("/user-tier2")
    public ResponseEntity<Map<String, Object>> userTier2Endpoint() {
        log.info("User Tier 2 endpoint accessed");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User Tier 2 - 5 requests per second");
        response.put("rateLimit", "5 req/sec, 300 req/min, 5000 req/hour, 50000 req/day");
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * User Tier 3 endpoint - 10 requests per second.
     */
    @GetMapping("/user-tier3")
    public ResponseEntity<Map<String, Object>> userTier3Endpoint() {
        log.info("User Tier 3 endpoint accessed");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User Tier 3 - 10 requests per second");
        response.put("rateLimit", "10 req/sec, 600 req/min, 10000 req/hour, 100000 req/day");
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * User Tier 4 endpoint - 15 requests per second.
     */
    @GetMapping("/user-tier4")
    public ResponseEntity<Map<String, Object>> userTier4Endpoint() {
        log.info("User Tier 4 endpoint accessed");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User Tier 4 - 15 requests per second");
        response.put("rateLimit", "15 req/sec, 900 req/min, 15000 req/hour, 150000 req/day");
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * User Tier 5 endpoint - 20 requests per second.
     */
    @GetMapping("/user-tier5")
    public ResponseEntity<Map<String, Object>> userTier5Endpoint() {
        log.info("User Tier 5 endpoint accessed");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User Tier 5 - 20 requests per second");
        response.put("rateLimit", "20 req/sec, 1200 req/min, 20000 req/hour, 200000 req/day");
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }

    /**
     * Debug endpoint to check rate limiting configuration.
     */
    @GetMapping("/debug-config")
    public ResponseEntity<Map<String, Object>> debugConfig() {
        log.info("Debug config endpoint accessed");
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Rate limiting configuration debug");
        response.put("timestamp", LocalDateTime.now());
        response.put("status", "success");
        
        return ResponseEntity.ok(response);
    }
}
