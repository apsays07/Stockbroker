package com.riseup.backend.cache;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.service.AuditService;
import com.riseup.backend.core.exception.RateLimitExceededException;
import com.riseup.backend.security.rate.RedisRateLimitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class RateLimitTests {

    private RedisTemplate<String, Object> mockTemplate;
    private ValueOperations<String, Object> mockValueOps;
    private AuditService mockAuditService;
    private RedisRateLimitService rateLimitService;

    @SuppressWarnings("unchecked")
    @BeforeEach
    public void setUp() {
        mockTemplate = mock(RedisTemplate.class);
        mockValueOps = mock(ValueOperations.class);
        mockAuditService = mock(AuditService.class);
        
        when(mockTemplate.opsForValue()).thenReturn(mockValueOps);
        
        rateLimitService = new RedisRateLimitService(mockTemplate, mockAuditService);
    }

    @Test
    public void testRequestAllowedWithinLimit() {
        when(mockValueOps.increment(anyString())).thenReturn(3L);

        assertDoesNotThrow(() -> {
            rateLimitService.checkRateLimit("login", "user@test.com", 5, Duration.ofMinutes(15), "127.0.0.1");
        });
        
        verify(mockTemplate, never()).expire(anyString(), any(Duration.class));
        verify(mockAuditService, never()).logAction(any(), any(), anyString(), anyString());
    }

    @Test
    public void testFirstRequestConfiguresExpiry() {
        when(mockValueOps.increment(anyString())).thenReturn(1L);

        assertDoesNotThrow(() -> {
            rateLimitService.checkRateLimit("login", "user@test.com", 5, Duration.ofMinutes(15), "127.0.0.1");
        });
        
        verify(mockTemplate, times(1)).expire(eq("ratelimit:login:user@test.com"), eq(Duration.ofMinutes(15)));
    }

    @Test
    public void testRequestBlockedOverLimitAndAudited() {
        when(mockValueOps.increment(anyString())).thenReturn(6L);

        assertThrows(RateLimitExceededException.class, () -> {
            rateLimitService.checkRateLimit("login", "user@test.com", 5, Duration.ofMinutes(15), "127.0.0.1");
        });

        verify(mockAuditService, times(1)).logAction(
                isNull(),
                eq(AuditActionType.RATE_LIMIT_EXCEEDED),
                contains("Limit: 5/15m"),
                eq("127.0.0.1")
        );
    }

    @Test
    public void testGracefulFallbackOnRedisConnectionFailure() {
        when(mockValueOps.increment(anyString())).thenThrow(new RedisConnectionFailureException("Redis offline"));

        assertDoesNotThrow(() -> {
            rateLimitService.checkRateLimit("login", "user@test.com", 5, Duration.ofMinutes(15), "127.0.0.1");
        });
    }
}
