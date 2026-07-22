package com.riseup.backend.security.rate;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.service.AuditService;
import com.riseup.backend.core.exception.RateLimitExceededException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@Slf4j
public class RedisRateLimitService {

    private final RedisTemplate<String, Object> rateLimitRedisTemplate;
    private final AuditService auditService;

    public RedisRateLimitService(
            @Qualifier("rateLimitRedisTemplate") RedisTemplate<String, Object> rateLimitRedisTemplate,
            AuditService auditService) {
        this.rateLimitRedisTemplate = rateLimitRedisTemplate;
        this.auditService = auditService;
    }

    public void checkRateLimit(String action, String identifier, int maxRequests, Duration window, String ipAddress) {
        String key = "ratelimit:" + action + ":" + identifier;
        try {
            Long currentCount = rateLimitRedisTemplate.opsForValue().increment(key);
            if (currentCount == null) {
                return;
            }
            if (currentCount == 1) {
                rateLimitRedisTemplate.expire(key, window);
            }
            if (currentCount > maxRequests) {
                log.warn("Rate limit exceeded for action={} identifier={}. Count={}", action, identifier, currentCount);
                try {
                    auditService.logAction(null, AuditActionType.RATE_LIMIT_EXCEEDED, 
                            "Action: " + action + ", Identifier: " + identifier + ", Limit: " + maxRequests + "/" + window.toMinutes() + "m", 
                            ipAddress);
                } catch (Exception ae) {
                    log.error("Failed to log rate limit audit action", ae);
                }
                throw new RateLimitExceededException("Too many requests. Please try again later.");
            }
        } catch (RateLimitExceededException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Redis rate limiter connection failure for key={}: {}. Bypassing limit checks.", key, e.getMessage());
        }
    }
}
