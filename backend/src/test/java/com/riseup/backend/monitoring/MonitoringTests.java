package com.riseup.backend.monitoring;

import com.riseup.backend.monitoring.alert.SlowRequestInterceptor;
import com.riseup.backend.monitoring.dto.AlertResponse;
import com.riseup.backend.monitoring.health.*;
import com.riseup.backend.monitoring.metrics.RequestMetricsFilter;
import com.riseup.backend.monitoring.metrics.WebSocketMetricsListener;
import com.riseup.backend.monitoring.service.*;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.cache.CacheManager;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class MonitoringTests {

    private MeterRegistry meterRegistry;

    @BeforeEach
    public void setUp() {
        meterRegistry = new SimpleMeterRegistry();
    }

    @Test
    public void testJvmMonitoringService() {
        JvmMonitoringService service = new JvmMonitoringService(meterRegistry);
        Map<String, Object> memory = service.getMemoryMetrics();
        Map<String, Object> cpu = service.getCpuMetrics();
        Map<String, Object> threads = service.getThreadMetrics();
        Map<String, Object> gc = service.getGcMetrics();

        assertNotNull(memory);
        assertNotNull(cpu);
        assertNotNull(threads);
        assertNotNull(gc);

        assertTrue(memory.containsKey("heapUsedBytes"));
        assertTrue(cpu.containsKey("availableProcessors"));
        assertTrue(threads.containsKey("liveThreadsCount"));
        assertTrue(gc.containsKey("gcCollectionsCount"));
    }

    @Test
    public void testBusinessMetricsService() {
        BusinessMetricsService service = new BusinessMetricsService(meterRegistry);
        service.recordRegistration();
        service.recordLoginSuccess();
        service.recordLoginFailure();
        service.recordOrderPlaced();
        service.recordOrderExecuted(100.0, 5.0);

        assertEquals(1.0, meterRegistry.counter("riseup.auth.register.total").count());
        assertEquals(1.0, meterRegistry.counter("riseup.auth.login.success.total").count());
        assertEquals(1.0, meterRegistry.counter("riseup.auth.login.failed.total").count());
        assertEquals(1.0, meterRegistry.counter("riseup.trading.orders.placed.total").count());
        assertEquals(1.0, meterRegistry.counter("riseup.trading.orders.executed.total").count());
        assertEquals(1, service.getTodayOrdersCount());
        assertEquals(1, service.getTodayTradesCount());
        assertEquals(5.0, service.getTodayRevenue());
    }

    @Test
    public void testPerformanceMetricsService() {
        PerformanceMetricsService service = new PerformanceMetricsService(meterRegistry);
        service.recordLoginTime(150);
        service.recordLoginTime(350); 
        service.recordDashboardTime(600);
        service.recordSearchTime(300);
        service.recordOrderPlacementTime(500);
        service.recordPortfolioTime(600);
        service.recordKafkaPublishTime(50);
        service.recordRedisQueryTime(20);

        assertEquals(1.0, meterRegistry.counter("riseup.sla.violations", "operation", "login").count());
        assertEquals(1.0, meterRegistry.counter("riseup.sla.violations", "operation", "dashboard").count());
        assertEquals(1.0, meterRegistry.counter("riseup.sla.violations", "operation", "search").count());
        assertEquals(1.0, meterRegistry.counter("riseup.sla.violations", "operation", "order_placement").count());
        assertEquals(1.0, meterRegistry.counter("riseup.sla.violations", "operation", "portfolio").count());
        assertTrue(service.getAverageLatency("login") > 0.0);
        assertEquals(0.0, service.getAverageLatency("non_existent"));
    }

    @Test
    public void testBusinessMetricsServiceComprehensive() {
        BusinessMetricsService service = new BusinessMetricsService(meterRegistry);
        service.recordPasswordReset();
        service.recordOtpGenerated();
        service.recordOtpVerified();
        service.recordOrderCancelled();
        service.recordDeposit();
        service.recordWithdrawal();
        service.recordPortfolioUpdate();
        service.recordEmailSent();
        service.recordSmsSent();
        service.recordPushNotificationSent();
        service.recordAuditEvent();
        service.recordKafkaPublished();
        service.recordKafkaConsumed();
        service.recordKafkaDlt();
        service.setActiveTraders(15);

        assertEquals(1, meterRegistry.counter("riseup.auth.password.reset.total").count());
        assertEquals(1, meterRegistry.counter("riseup.auth.otp.generated.total").count());
        assertEquals(1, meterRegistry.counter("riseup.auth.otp.verified.total").count());
        assertEquals(1, meterRegistry.counter("riseup.trading.orders.cancelled.total").count());
        assertEquals(1, meterRegistry.counter("riseup.wallet.deposits.total").count());
        assertEquals(1, meterRegistry.counter("riseup.wallet.withdrawals.total").count());
        assertEquals(1, meterRegistry.counter("riseup.portfolio.updates.total").count());
        assertEquals(1, meterRegistry.counter("riseup.notifications.emails.total").count());
        assertEquals(1, meterRegistry.counter("riseup.notifications.sms.total").count());
        assertEquals(1, meterRegistry.counter("riseup.notifications.push.total").count());
        assertEquals(1, meterRegistry.counter("riseup.audit.events.total").count());
        assertEquals(1, meterRegistry.counter("riseup.kafka.events.published.total").count());
        assertEquals(1, meterRegistry.counter("riseup.kafka.events.consumed.total").count());
        assertEquals(1, meterRegistry.counter("riseup.kafka.events.dlt.total").count());
        assertEquals(15, service.getActiveTradersCount());

        service.resetDailyStats();
        assertEquals(0, service.getTodayOrdersCount());
        assertEquals(0, service.getTodayTradesCount());
        assertEquals(0.0, service.getTodayRevenue());
        assertEquals(0.0, service.getTodayBrokerage());
    }

    @Test
    public void testCacheMetricsService() {
        CacheManager cacheManager = mock(CacheManager.class);
        when(cacheManager.getCacheNames()).thenReturn(Collections.singletonList("users"));

        CacheMetricsService service = new CacheMetricsService(meterRegistry, cacheManager);
        Map<String, Object> stats = service.getCacheStatistics();

        assertNotNull(stats);
        assertEquals("users", stats.get("largestCacheRegion"));
    }

    @Test
    public void testWebSocketMetricsListener() {
        SimpUserRegistry simpUserRegistry = mock(SimpUserRegistry.class);
        WebSocketMetricsListener listener = new WebSocketMetricsListener(simpUserRegistry, meterRegistry);

        listener.recordMessageSent();
        listener.recordMessageReceived();

        assertEquals(1, listener.getMessagesSent());
        assertEquals(1, listener.getMessagesReceived());
    }

    @Test
    public void testRequestMetricsFilter() throws ServletException, IOException {
        RequestMetricsFilter filter = new RequestMetricsFilter(meterRegistry);

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/stocks");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(200);

        FilterChain filterChain = mock(FilterChain.class);

        filter.doFilter(request, response, filterChain);

        assertEquals(1.0, meterRegistry.counter("riseup.http.requests.total").count());
        assertFalse(filter.getAverageLatencies().isEmpty());
    }

    @Test
    public void testSlowRequestInterceptor() {
        SlowRequestInterceptor interceptor = new SlowRequestInterceptor();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/slow");
        MockHttpServletResponse response = new MockHttpServletResponse();

        interceptor.preHandle(request, response, null);
        request.setAttribute("startTime", System.currentTimeMillis() - 600);

        interceptor.afterCompletion(request, response, null, null);

        List<Map<String, Object>> slow = interceptor.getSlowRequests();
        assertFalse(slow.isEmpty());
        assertEquals("/api/slow", slow.get(0).get("uri"));
    }

    @Test
    public void testMonitoringAlertService() {
        DatabaseHealthIndicator db = mock(DatabaseHealthIndicator.class);
        RedisHealthIndicator redis = mock(RedisHealthIndicator.class);
        SMTPHealthIndicator smtp = mock(SMTPHealthIndicator.class);
        DiskHealthIndicator disk = mock(DiskHealthIndicator.class);
        JvmMonitoringService jvm = mock(JvmMonitoringService.class);
        CacheMetricsService cache = mock(CacheMetricsService.class);
        BusinessMetricsService business = mock(BusinessMetricsService.class);

        when(db.health()).thenReturn(Health.down().build());
        when(redis.health()).thenReturn(Health.up().build());
        when(smtp.health()).thenReturn(Health.up().build());
        when(disk.health()).thenReturn(Health.up().build());
        when(jvm.getCpuMetrics()).thenReturn(Collections.emptyMap());
        when(jvm.getMemoryMetrics()).thenReturn(Collections.emptyMap());
        when(cache.getCacheStatistics()).thenReturn(Collections.emptyMap());

        MonitoringAlertService service = new MonitoringAlertService(db, redis, smtp, disk, jvm, cache, business);

        List<AlertResponse> alerts = service.getAlerts();
        assertFalse(alerts.isEmpty());
        assertEquals("Database Connection Down", alerts.get(0).getTitle());
    }
}
