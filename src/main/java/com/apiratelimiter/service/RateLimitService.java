package com.apiratelimiter.service;

import com.apiratelimiter.config.RateLimitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

/**
 * Service class for handling API rate limiting using Redis.
 * Implements sliding window rate limiting algorithm.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimitService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RateLimitConfig rateLimitConfig;

    private static final String RATE_LIMIT_KEY_PREFIX = "rate_limit:";
    private static final String SECOND_SUFFIX = ":second";
    private static final String MINUTE_SUFFIX = ":minute";
    private static final String HOUR_SUFFIX = ":hour";
    private static final String DAY_SUFFIX = ":day";

    /**
     * Check if a request is allowed based on rate limiting rules.
     *
     * @param clientId the client identifier (IP, API key, etc.)
     * @param endpoint the API endpoint being accessed
     * @return RateLimitResult containing the decision and remaining limits
     */
    public RateLimitResult checkRateLimit(String clientId, String endpoint) {
        RateLimitConfig.RateLimitSettings settings = rateLimitConfig.getSettingsForEndpoint(endpoint);
        
        String secondKey = buildKey(clientId, endpoint, SECOND_SUFFIX);
        String minuteKey = buildKey(clientId, endpoint, MINUTE_SUFFIX);
        String hourKey = buildKey(clientId, endpoint, HOUR_SUFFIX);
        String dayKey = buildKey(clientId, endpoint, DAY_SUFFIX);

        long currentTime = Instant.now().getEpochSecond();
        long currentTimeMillis = System.currentTimeMillis();
        
        // Check second limit (if configured)
        if (settings.getRequestsPerSecond() > 0) {
            long secondCount = getCurrentCountMillis(secondKey, currentTimeMillis, 1000);
            log.debug("Second count for {}: {} (limit: {})", secondKey, secondCount, settings.getRequestsPerSecond());
            if (secondCount >= settings.getRequestsPerSecond()) {
                return RateLimitResult.rateLimited("Second limit exceeded", 
                    1, // retry after 1 second
                    getRemainingLimits(clientId, endpoint, settings));
            }
        }
        
        // Check minute limit
        long minuteCount = getCurrentCount(minuteKey, currentTime, 60);
        if (minuteCount >= settings.getRequestsPerMinute()) {
            return RateLimitResult.rateLimited("Minute limit exceeded", 
                60, // retry after 1 minute
                getRemainingLimits(clientId, endpoint, settings));
        }

        // Check hour limit
        long hourCount = getCurrentCount(hourKey, currentTime, 3600);
        if (hourCount >= settings.getRequestsPerHour()) {
            return RateLimitResult.rateLimited("Hour limit exceeded", 
                3600, // retry after 1 hour
                getRemainingLimits(clientId, endpoint, settings));
        }

        // Check day limit
        long dayCount = getCurrentCount(dayKey, currentTime, 86400);
        if (dayCount >= settings.getRequestsPerDay()) {
            return RateLimitResult.rateLimited("Day limit exceeded", 
                86400, // retry after 1 day
                getRemainingLimits(clientId, endpoint, settings));
        }

        // Increment counters
        if (settings.getRequestsPerSecond() > 0) {
            incrementCounterMillis(secondKey, currentTimeMillis, 1000);
            log.debug("Incremented second counter for {} at time {}", secondKey, currentTimeMillis);
        }
        incrementCounter(minuteKey, currentTime, 60);
        incrementCounter(hourKey, currentTime, 3600);
        incrementCounter(dayKey, currentTime, 86400);

        return RateLimitResult.allowed(getRemainingLimits(clientId, endpoint, settings));
    }

    /**
     * Get current count for a specific time window.
     */
    private long getCurrentCount(String key, long currentTime, int windowSeconds) {
        try {
            long windowStart = currentTime - windowSeconds;
            
            // Remove expired entries
            redisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);
            
            // Count current entries
            return redisTemplate.opsForZSet().zCard(key);
        } catch (Exception e) {
            log.error("Error getting current count for key: {}", key, e);
            return 0; // Return 0 to allow the request when Redis is unavailable
        }
    }

    /**
     * Get current count for a specific time window using milliseconds.
     */
    private long getCurrentCountMillis(String key, long currentTimeMillis, int windowMillis) {
        try {
            long windowStart = currentTimeMillis - windowMillis;
            
            // Remove expired entries
            redisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);
            
            // Count current entries
            return redisTemplate.opsForZSet().zCard(key);
        } catch (Exception e) {
            log.error("Error getting current count for key: {}", key, e);
            return 0; // Return 0 to allow the request when Redis is unavailable
        }
    }

    /**
     * Increment counter for a specific time window.
     */
    private void incrementCounter(String key, long currentTime, int windowSeconds) {
        try {
            redisTemplate.opsForZSet().add(key, currentTime, currentTime);
            redisTemplate.expire(key, windowSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Error incrementing counter for key: {}", key, e);
            // Continue execution even if Redis increment fails
        }
    }

    /**
     * Increment counter for a specific time window using milliseconds.
     */
    private void incrementCounterMillis(String key, long currentTimeMillis, int windowMillis) {
        try {
            redisTemplate.opsForZSet().add(key, currentTimeMillis, currentTimeMillis);
            redisTemplate.expire(key, windowMillis / 1000, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Error incrementing counter for key: {}", key, e);
            // Continue execution even if Redis increment fails
        }
    }

    /**
     * Build Redis key for rate limiting.
     */
    private String buildKey(String clientId, String endpoint, String suffix) {
        return RATE_LIMIT_KEY_PREFIX + clientId + ":" + endpoint + suffix;
    }

    /**
     * Get remaining limits for all time windows.
     */
    private RemainingLimits getRemainingLimits(String clientId, String endpoint, 
                                             RateLimitConfig.RateLimitSettings settings) {
        long currentTime = Instant.now().getEpochSecond();
        
        String secondKey = buildKey(clientId, endpoint, SECOND_SUFFIX);
        String minuteKey = buildKey(clientId, endpoint, MINUTE_SUFFIX);
        String hourKey = buildKey(clientId, endpoint, HOUR_SUFFIX);
        String dayKey = buildKey(clientId, endpoint, DAY_SUFFIX);

        long secondRemaining = settings.getRequestsPerSecond() > 0 ? 
            settings.getRequestsPerSecond() - getCurrentCountMillis(secondKey, System.currentTimeMillis(), 1000) : 0;
        long minuteRemaining = settings.getRequestsPerMinute() - getCurrentCount(minuteKey, currentTime, 60);
        long hourRemaining = settings.getRequestsPerHour() - getCurrentCount(hourKey, currentTime, 3600);
        long dayRemaining = settings.getRequestsPerDay() - getCurrentCount(dayKey, currentTime, 86400);

        return new RemainingLimits(
            Math.max(0, secondRemaining),
            Math.max(0, minuteRemaining),
            Math.max(0, hourRemaining),
            Math.max(0, dayRemaining)
        );
    }

    /**
     * Result class for rate limiting decisions.
     */
    public static class RateLimitResult {
        private final boolean allowed;
        private final String reason;
        private final long retryAfterSeconds;
        private final RemainingLimits remainingLimits;

        private RateLimitResult(boolean allowed, String reason, long retryAfterSeconds, 
                              RemainingLimits remainingLimits) {
            this.allowed = allowed;
            this.reason = reason;
            this.retryAfterSeconds = retryAfterSeconds;
            this.remainingLimits = remainingLimits;
        }

        public static RateLimitResult allowed(RemainingLimits remainingLimits) {
            return new RateLimitResult(true, null, 0, remainingLimits);
        }

        public static RateLimitResult rateLimited(String reason, long retryAfterSeconds, 
                                                RemainingLimits remainingLimits) {
            return new RateLimitResult(false, reason, retryAfterSeconds, remainingLimits);
        }

        // Getters
        public boolean isAllowed() { return allowed; }
        public String getReason() { return reason; }
        public long getRetryAfterSeconds() { return retryAfterSeconds; }
        public RemainingLimits getRemainingLimits() { return remainingLimits; }
    }

    /**
     * Class representing remaining limits for different time windows.
     */
    public static class RemainingLimits {
        private final long secondRemaining;
        private final long minuteRemaining;
        private final long hourRemaining;
        private final long dayRemaining;

        public RemainingLimits(long secondRemaining, long minuteRemaining, long hourRemaining, long dayRemaining) {
            this.secondRemaining = secondRemaining;
            this.minuteRemaining = minuteRemaining;
            this.hourRemaining = hourRemaining;
            this.dayRemaining = dayRemaining;
        }

        // Getters
        public long getSecondRemaining() { return secondRemaining; }
        public long getMinuteRemaining() { return minuteRemaining; }
        public long getHourRemaining() { return hourRemaining; }
        public long getDayRemaining() { return dayRemaining; }
    }
}
