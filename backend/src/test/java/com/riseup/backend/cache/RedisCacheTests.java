package com.riseup.backend.cache;

import com.riseup.backend.config.RedisConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.data.redis.RedisConnectionFailureException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;

public class RedisCacheTests {

    private CacheErrorHandler errorHandler;
    private Cache mockCache;

    @BeforeEach
    public void setUp() {
        RedisConfig config = new RedisConfig();
        org.springframework.test.util.ReflectionTestUtils.setField(config, "meterRegistry", 
                mock(io.micrometer.core.instrument.MeterRegistry.class, Mockito.RETURNS_DEEP_STUBS));
        errorHandler = config.errorHandler();
        mockCache = mock(Cache.class);
    }

    @Test
    public void testGetErrorHandlerGracefulFallback() {
        assertDoesNotThrow(() -> {
            errorHandler.handleCacheGetError(
                    new RedisConnectionFailureException("Redis Connection Refused"),
                    mockCache,
                    "test-key"
            );
        });
    }

    @Test
    public void testPutErrorHandlerGracefulFallback() {
        assertDoesNotThrow(() -> {
            errorHandler.handleCachePutError(
                    new RedisConnectionFailureException("Redis Connection Refused"),
                    mockCache,
                    "test-key",
                    "test-val"
            );
        });
    }

    @Test
    public void testEvictErrorHandlerGracefulFallback() {
        assertDoesNotThrow(() -> {
            errorHandler.handleCacheEvictError(
                    new RedisConnectionFailureException("Redis Connection Refused"),
                    mockCache,
                    "test-key"
            );
        });
    }

    @Test
    public void testClearErrorHandlerGracefulFallback() {
        assertDoesNotThrow(() -> {
            errorHandler.handleCacheClearError(
                    new RedisConnectionFailureException("Redis Connection Refused"),
                    mockCache
            );
        });
    }
}
