package com.apiratelimiter.interceptor;

import com.apiratelimiter.service.RateLimitService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

/**
 * Interceptor for applying rate limiting to HTTP requests.
 * Checks rate limits before processing requests and returns appropriate responses.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RateLimitService rateLimitService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, 
                           Object handler) throws Exception {
        
        String clientId = getClientId(request);
        String endpoint = request.getRequestURI();
        
        log.debug("Checking rate limit for client: {} on endpoint: {}", clientId, endpoint);
        
        RateLimitService.RateLimitResult result = rateLimitService.checkRateLimit(clientId, endpoint);
        
        if (!result.isAllowed()) {
            handleRateLimitExceeded(response, result);
            return false;
        }
        
        // Add rate limit headers to response
        addRateLimitHeaders(response, result);
        
        return true;
    }

    /**
     * Get client identifier from request.
     * Can be customized to use API keys, user IDs, or other identifiers.
     */
    private String getClientId(HttpServletRequest request) {
        // Try to get API key from header first
        String apiKey = request.getHeader("X-API-Key");
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return apiKey;
        }
        
        // Fall back to IP address
        String clientIp = getClientIpAddress(request);
        return clientIp;
    }

    /**
     * Extract client IP address from request.
     * Handles various proxy scenarios.
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    /**
     * Handle rate limit exceeded scenario.
     */
    private void handleRateLimitExceeded(HttpServletResponse response, 
                                       RateLimitService.RateLimitResult result) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Retry-After", String.valueOf(result.getRetryAfterSeconds()));
        
        // Add rate limit headers
        addRateLimitHeaders(response, result);
        
        // Create error response
        String errorResponse = String.format(
            "{\"error\":\"Rate limit exceeded\",\"message\":\"%s\",\"retryAfter\":%d}",
            result.getReason(),
            result.getRetryAfterSeconds()
        );
        
        response.getWriter().write(errorResponse);
        log.warn("Rate limit exceeded: {}", result.getReason());
    }

    /**
     * Add rate limit headers to response.
     */
    private void addRateLimitHeaders(HttpServletResponse response, 
                                   RateLimitService.RateLimitResult result) {
        RateLimitService.RemainingLimits limits = result.getRemainingLimits();
        
        // Add second-level header if applicable (for endpoints with per-second rate limiting)
        if (limits.getSecondRemaining() >= 0) {
            response.setHeader("X-RateLimit-Limit-Second", String.valueOf(limits.getSecondRemaining()));
        }
        
        response.setHeader("X-RateLimit-Limit-Minute", String.valueOf(limits.getMinuteRemaining()));
        response.setHeader("X-RateLimit-Limit-Hour", String.valueOf(limits.getHourRemaining()));
        response.setHeader("X-RateLimit-Limit-Day", String.valueOf(limits.getDayRemaining()));
        
        if (!result.isAllowed()) {
            response.setHeader("X-RateLimit-Retry-After", String.valueOf(result.getRetryAfterSeconds()));
        }
    }
}
