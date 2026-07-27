package com.riseup.backend.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;

@Slf4j
public class CustomCacheErrorHandler implements CacheErrorHandler {

    private final Counter fallbackCounter;
    private final Counter fallbackSuccessCounter;

    public CustomCacheErrorHandler(MeterRegistry meterRegistry) {
        this.fallbackCounter = meterRegistry.counter("cache_fallback_total");
        this.fallbackSuccessCounter = meterRegistry.counter("cache_fallback_success");
    }

    @Override
    public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
        log.warn("Cache get failed for key {} in cache {}, falling back to DB: {}", key, cache.getName(), exception.getMessage());
        CacheFallbackContext.setFallback(true);
        fallbackCounter.increment();
        fallbackSuccessCounter.increment();
    }

    @Override
    public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
        log.warn("Cache put failed for key {} in cache {}: {}", key, cache.getName(), exception.getMessage());
        fallbackCounter.increment();
    }

    @Override
    public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
        log.warn("Cache evict failed for key {} in cache {}: {}", key, cache.getName(), exception.getMessage());
        fallbackCounter.increment();
    }

    @Override
    public void handleCacheClearError(RuntimeException exception, Cache cache) {
        log.warn("Cache clear failed in cache {}: {}", cache.getName(), exception.getMessage());
        fallbackCounter.increment();
    }
}
