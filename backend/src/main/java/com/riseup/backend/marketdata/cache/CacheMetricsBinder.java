package com.riseup.backend.marketdata.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.actuate.metrics.cache.CacheMetricsRegistrar;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.cache.enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class CacheMetricsBinder implements CommandLineRunner {

    private final CacheManager cacheManager;
    private final CacheMetricsRegistrar cacheMetricsRegistrar;

    public CacheMetricsBinder(CacheManager cacheManager, CacheMetricsRegistrar cacheMetricsRegistrar) {
        this.cacheManager = cacheManager;
        this.cacheMetricsRegistrar = cacheMetricsRegistrar;
    }

    @Override
    public void run(String... args) {
        log.info("Binding Micrometer metrics for active caches using CacheMetricsRegistrar...");
        try {
            for (String cacheName : cacheManager.getCacheNames()) {
                org.springframework.cache.Cache cache = cacheManager.getCache(cacheName);
                if (cache != null) {
                    cacheMetricsRegistrar.bindCacheToRegistry(cache);
                    log.debug("Bound metrics for cache region: {}", cacheName);
                }
            }
            log.info("Micrometer cache metrics binding completed.");
        } catch (Exception e) {
            log.warn("Failed to bind cache metrics: {}", e.getMessage());
        }
    }
}
