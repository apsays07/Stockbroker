package com.riseup.backend.admin.controller;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.service.AuditService;
import com.riseup.backend.core.dto.ApiResponse;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.search.Search;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/cache")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Cache Management", description = "Endpoints for administrators to manage and inspect caches")
@Slf4j
public class AdminCacheController {

    private final CacheManager cacheManager;
    private final RedisTemplate<String, Object> redisTemplate;
    private final MeterRegistry meterRegistry;
    private final AuditService auditService;

    public AdminCacheController(
            CacheManager cacheManager,
            RedisTemplate<String, Object> redisTemplate,
            MeterRegistry meterRegistry,
            AuditService auditService) {
        this.cacheManager = cacheManager;
        this.redisTemplate = redisTemplate;
        this.meterRegistry = meterRegistry;
        this.auditService = auditService;
    }

    @GetMapping("/names")
    @Operation(summary = "Get Cache Names", description = "Retrieves names of all active cache regions")
    public ResponseEntity<ApiResponse<Collection<String>>> getCacheNames() {
        return ResponseEntity.ok(ApiResponse.success(cacheManager.getCacheNames(), "Cache names retrieved successfully"));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get Cache Statistics", description = "Retrieves Redis information and hit/miss metrics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        
        // 1. Connection status
        boolean redisAvailable = false;
        try (RedisConnection connection = redisTemplate.getConnectionFactory().getConnection()) {
            redisAvailable = !connection.isClosed();
            if (redisAvailable) {
                Properties info = connection.info();
                stats.put("redis_version", info.getProperty("redis_version"));
                stats.put("connected_clients", info.getProperty("connected_clients"));
                stats.put("used_memory_human", info.getProperty("used_memory_human"));
                stats.put("uptime_in_seconds", info.getProperty("uptime_in_seconds"));
            }
        } catch (Exception e) {
            log.warn("Redis connectivity failure during statistics query: {}", e.getMessage());
        }
        stats.put("redis_active", redisAvailable);
        stats.put("cache_manager_type", cacheManager.getClass().getSimpleName());

        // 2. Cache metrics
        Map<String, Object> cacheStats = new LinkedHashMap<>();
        for (String cacheName : cacheManager.getCacheNames()) {
            Map<String, Object> m = new HashMap<>();
            double hits = 0;
            double misses = 0;
            try {
                Search hitSearch = meterRegistry.find("cache.gets").tag("cache", cacheName).tag("result", "hit");
                if (hitSearch.functionCounter() != null) {
                    hits = hitSearch.functionCounter().count();
                }
                Search missSearch = meterRegistry.find("cache.gets").tag("cache", cacheName).tag("result", "miss");
                if (missSearch.functionCounter() != null) {
                    misses = missSearch.functionCounter().count();
                }
            } catch (Exception e) {
                // Metric not bound yet
            }
            m.put("hits", hits);
            m.put("misses", misses);
            double hitRate = (hits + misses > 0) ? (hits / (hits + misses)) * 100 : 0.0;
            m.put("hit_rate_pct", Math.round(hitRate * 100.0) / 100.0);
            cacheStats.put(cacheName, m);
        }
        stats.put("caches", cacheStats);

        return ResponseEntity.ok(ApiResponse.success(stats, "Cache statistics retrieved successfully"));
    }

    @DeleteMapping("/{cacheName}")
    @Operation(summary = "Evict Cache Region", description = "Evicts all entries in a specific cache region")
    public ResponseEntity<ApiResponse<Void>> evictCache(@PathVariable String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache == null) {
            throw new com.riseup.backend.core.exception.ResourceNotFoundException("Cache region not found: " + cacheName);
        }
        cache.clear();
        log.info("Admin evicted cache region: {}", cacheName);
        auditService.logAction(null, AuditActionType.CACHE_EVICTED, "Evicted cache region: " + cacheName, "127.0.0.1");
        return ResponseEntity.ok(ApiResponse.emptySuccess("Cache region " + cacheName + " evicted successfully."));
    }

    @DeleteMapping("/all")
    @Operation(summary = "Evict All Caches", description = "Evicts all entries across all cache regions")
    public ResponseEntity<ApiResponse<Void>> evictAllCaches() {
        for (String cacheName : cacheManager.getCacheNames()) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.clear();
            }
        }
        log.info("Admin cleared all cache regions");
        auditService.logAction(null, AuditActionType.CACHE_CLEARED, "Evicted all cache regions", "127.0.0.1");
        return ResponseEntity.ok(ApiResponse.emptySuccess("All cache regions evicted successfully."));
    }
}
