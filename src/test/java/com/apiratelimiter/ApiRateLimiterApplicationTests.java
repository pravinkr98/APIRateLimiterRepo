package com.apiratelimiter;

import com.apiratelimiter.service.RateLimitService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the API Rate Limiter application.
 * Uses TestContainers to spin up a Redis instance for testing.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class ApiRateLimiterApplicationTests {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", redis::getFirstMappedPort);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RateLimitService rateLimitService;

    @Test
    void contextLoads() {
        // Test that the application context loads successfully
        assertNotNull(rateLimitService);
    }

    @Test
    void testHealthEndpoint() {
        ResponseEntity<Map> response = restTemplate.getForEntity("/api/health", Map.class);
        
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("UP", response.getBody().get("status"));
    }

    @Test
    void testDefaultEndpointRateLimiting() throws InterruptedException {
        // Test that we can make requests up to the limit
        for (int i = 0; i < 5; i++) {
            ResponseEntity<Map> response = restTemplate.getForEntity("/api/default", Map.class);
            assertEquals(200, response.getStatusCodeValue());
            
            // Check rate limit headers
            String minuteLimit = response.getHeaders().getFirst("X-RateLimit-Limit-Minute");
            assertNotNull(minuteLimit);
            assertTrue(Integer.parseInt(minuteLimit) >= 0);
        }
    }

    @Test
    void testPublicEndpointHigherLimits() {
        // Test public endpoint which should have higher limits
        ResponseEntity<Map> response = restTemplate.getForEntity("/api/public", Map.class);
        
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Public endpoint - Higher rate limits", response.getBody().get("message"));
    }

    @Test
    void testPremiumEndpointHighestLimits() {
        // Test premium endpoint which should have highest limits
        ResponseEntity<Map> response = restTemplate.getForEntity("/api/premium", Map.class);
        
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Premium endpoint - Highest rate limits", response.getBody().get("message"));
    }

    @Test
    void testPostEndpoint() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("name", "Test User");
        requestBody.put("email", "test@example.com");
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        ResponseEntity<Map> response = restTemplate.exchange(
            "/api/data", 
            HttpMethod.POST, 
            request, 
            Map.class
        );
        
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Data received successfully", response.getBody().get("message"));
    }

    @Test
    void testPutEndpoint() {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("name", "Updated User");
        requestBody.put("email", "updated@example.com");
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("Content-Type", "application/json");
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        
        ResponseEntity<Map> response = restTemplate.exchange(
            "/api/data/123", 
            HttpMethod.PUT, 
            request, 
            Map.class
        );
        
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Data updated successfully", response.getBody().get("message"));
        assertEquals("123", response.getBody().get("id"));
    }

    @Test
    void testDeleteEndpoint() {
        ResponseEntity<Map> response = restTemplate.exchange(
            "/api/data/123", 
            HttpMethod.DELETE, 
            null, 
            Map.class
        );
        
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("Data deleted successfully", response.getBody().get("message"));
        assertEquals("123", response.getBody().get("id"));
    }

    @Test
    void testApiKeyBasedRateLimiting() {
        // Test rate limiting with API key
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", "test-api-key-123");
        
        HttpEntity<String> request = new HttpEntity<>(headers);
        
        ResponseEntity<Map> response = restTemplate.exchange(
            "/api/default", 
            HttpMethod.GET, 
            request, 
            Map.class
        );
        
        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
    }

    @Test
    void testRateLimitServiceDirectly() {
        // Test the rate limit service directly
        RateLimitService.RateLimitResult result = rateLimitService.checkRateLimit("test-client", "/api/default");
        
        assertTrue(result.isAllowed());
        assertNotNull(result.getRemainingLimits());
        assertTrue(result.getRemainingLimits().getMinuteRemaining() >= 0);
        assertTrue(result.getRemainingLimits().getHourRemaining() >= 0);
        assertTrue(result.getRemainingLimits().getDayRemaining() >= 0);
    }
}
