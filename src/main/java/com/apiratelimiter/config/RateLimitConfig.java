package com.apiratelimiter.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * Configuration class for rate limiting settings.
 * Reads configuration from application.yml under the 'rate-limit' prefix.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "rate-limit")
public class RateLimitConfig {

    /**
     * Default rate limit settings for all endpoints
     */
    private RateLimitSettings defaultSettings = new RateLimitSettings();

    /**
     * Custom rate limit settings for specific endpoints
     */
    private Map<String, RateLimitSettings> endpoints;

    /**
     * Inner class representing rate limit settings for a specific endpoint
     */
    @Data
    public static class RateLimitSettings {
        private int requestsPerSecond = 0; // 0 means no per-second limit
        private int requestsPerMinute = 60;
        private int requestsPerHour = 1000;
        private int requestsPerDay = 10000;
    }

    /**
     * Get rate limit settings for a specific endpoint.
     * If no specific settings are found, returns the default settings.
     *
     * @param endpoint the endpoint path
     * @return rate limit settings for the endpoint
     */
    public RateLimitSettings getSettingsForEndpoint(String endpoint) {
        return endpoints != null && endpoints.containsKey(endpoint) 
            ? endpoints.get(endpoint) 
            : defaultSettings;
    }
}
