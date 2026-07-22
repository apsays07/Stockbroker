package com.riseup.backend.cache;

import com.riseup.backend.admin.controller.AdminCacheController;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.service.AuditService;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AdminCacheControllerTests {

    private CacheManager mockCacheManager;
    private RedisTemplate<String, Object> mockRedisTemplate;
    private MeterRegistry mockMeterRegistry;
    private AuditService mockAuditService;
    private AdminCacheController controller;

    @SuppressWarnings("unchecked")
    @BeforeEach
    public void setUp() {
        mockCacheManager = mock(CacheManager.class);
        mockRedisTemplate = mock(RedisTemplate.class);
        mockMeterRegistry = mock(MeterRegistry.class);
        mockAuditService = mock(AuditService.class);
        
        controller = new AdminCacheController(mockCacheManager, mockRedisTemplate, mockMeterRegistry, mockAuditService);
    }

    @Test
    public void testGetCacheNames() {
        Set<String> names = Set.of("market-data", "portfolio-holdings");
        when(mockCacheManager.getCacheNames()).thenReturn(names);

        ResponseEntity<?> response = controller.getCacheNames();
        assertNotNull(response.getBody());
        assertTrue(response.getStatusCode().is2xxSuccessful());
    }

    @Test
    public void testEvictCacheSuccess() {
        Cache mockCache = mock(Cache.class);
        when(mockCacheManager.getCache("market-data")).thenReturn(mockCache);

        ResponseEntity<?> response = controller.evictCache("market-data");
        assertTrue(response.getStatusCode().is2xxSuccessful());
        verify(mockCache, times(1)).clear();
        verify(mockAuditService, times(1)).logAction(
                isNull(),
                eq(AuditActionType.CACHE_EVICTED),
                contains("market-data"),
                eq("127.0.0.1")
        );
    }

    @Test
    public void testEvictAllCachesSuccess() {
        Set<String> names = Set.of("market-data", "portfolio-holdings");
        when(mockCacheManager.getCacheNames()).thenReturn(names);
        Cache mockCache1 = mock(Cache.class);
        Cache mockCache2 = mock(Cache.class);
        when(mockCacheManager.getCache("market-data")).thenReturn(mockCache1);
        when(mockCacheManager.getCache("portfolio-holdings")).thenReturn(mockCache2);

        ResponseEntity<?> response = controller.evictAllCaches();
        assertTrue(response.getStatusCode().is2xxSuccessful());
        verify(mockCache1, times(1)).clear();
        verify(mockCache2, times(1)).clear();
        verify(mockAuditService, times(1)).logAction(
                isNull(),
                eq(AuditActionType.CACHE_CLEARED),
                contains("Evicted all cache regions"),
                eq("127.0.0.1")
        );
    }
}
