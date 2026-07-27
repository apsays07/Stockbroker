package com.riseup.backend.cache;

import com.riseup.backend.security.rate.RedisLockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class CacheEvictionTests {

    private RedisTemplate<String, Object> mockLockTemplate;
    private ValueOperations<String, Object> mockValueOps;
    private RedisLockService lockService;

    @SuppressWarnings("unchecked")
    @BeforeEach
    public void setUp() {
        mockLockTemplate = mock(RedisTemplate.class);
        mockValueOps = mock(ValueOperations.class);
        when(mockLockTemplate.opsForValue()).thenReturn(mockValueOps);
        lockService = new RedisLockService(mockLockTemplate);
    }

    @Test
    public void testAcquireLockSuccessful() {
        when(mockValueOps.setIfAbsent(eq("lock:market:overview"), eq("uuid-1"), any(Duration.class)))
                .thenReturn(true);

        boolean result = lockService.acquireLock("market:overview", "uuid-1", Duration.ofSeconds(5));
        assertTrue(result);
    }

    @Test
    public void testAcquireLockDenied() {
        when(mockValueOps.setIfAbsent(eq("lock:market:overview"), eq("uuid-1"), any(Duration.class)))
                .thenReturn(false);

        boolean result = lockService.acquireLock("market:overview", "uuid-1", Duration.ofSeconds(5));
        assertFalse(result);
    }

    @Test
    public void testAcquireLockRedisDownFallback() {
        when(mockValueOps.setIfAbsent(anyString(), anyString(), any(Duration.class)))
                .thenThrow(new RedisConnectionFailureException("Redis offline"));

        boolean result = lockService.acquireLock("market:overview", "uuid-1", Duration.ofSeconds(5));
        assertTrue(result); // falls back to true to avoid locking out requests
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testReleaseLockExecutesScript() {
        lockService.releaseLock("market:overview", "uuid-1");
        verify(mockLockTemplate, times(1)).execute(
                any(RedisScript.class),
                any(List.class),
                eq("uuid-1")
        );
    }
}
