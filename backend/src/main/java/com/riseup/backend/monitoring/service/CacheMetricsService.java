package com.riseup.backend.monitoring.service;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
public class CacheMetricsService {

    private final MeterRegistry meterRegistry;
    private final CacheManager cacheManager;

    public CacheMetricsService(MeterRegistry meterRegistry, CacheManager cacheManager) {
        this.meterRegistry = meterRegistry;
        this.cacheManager = cacheManager;
    }

    public Map<String, Object> getCacheStatistics() {
        Map<String, Object> map = new HashMap<>();

        double hits = 0;
        double misses = 0;
        double evictions = 0;

        try {
            hits = meterRegistry.find("cache.gets").tag("result", "hit").functionCounter().count();
        } catch (Exception ignored) {}

        try {
            misses = meterRegistry.find("cache.gets").tag("result", "miss").functionCounter().count();
        } catch (Exception ignored) {}

        try {
            evictions = meterRegistry.find("cache.evictions").functionCounter().count();
        } catch (Exception ignored) {}

        double total = hits + misses;
        double hitRatio = total > 0 ? (hits / total) * 100.0 : 0.0;
        double missRatio = total > 0 ? (misses / total) * 100.0 : 0.0;

        map.put("cacheHits", hits);
        map.put("cacheMisses", misses);
        map.put("cacheEvictions", evictions);
        map.put("cacheHitRatioPercent", hitRatio);
        map.put("cacheMissRatioPercent", missRatio);

        String largestCache = "none";
        Collection<String> cacheNames = cacheManager.getCacheNames();
        if (!cacheNames.isEmpty()) {
            largestCache = cacheNames.iterator().next();
        }
        map.put("largestCacheRegion", largestCache);
        map.put("ttlExpirationsCount", 0); 

        return map;
    }
}
