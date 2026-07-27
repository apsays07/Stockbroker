package com.riseup.backend.monitoring.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class PerformanceMetricsService {

    private final MeterRegistry meterRegistry;

    private final Counter loginSlaViolations;
    private final Counter dashboardSlaViolations;
    private final Counter searchSlaViolations;
    private final Counter orderSlaViolations;
    private final Counter portfolioSlaViolations;

    private final Timer loginTimer;
    private final Timer dashboardTimer;
    private final Timer searchTimer;
    private final Timer orderPlacementTimer;
    private final Timer portfolioTimer;
    private final Timer kafkaPublishTimer;
    private final Timer redisQueryTimer;

    public PerformanceMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        this.loginSlaViolations = meterRegistry.counter("riseup.sla.violations", "operation", "login");
        this.dashboardSlaViolations = meterRegistry.counter("riseup.sla.violations", "operation", "dashboard");
        this.searchSlaViolations = meterRegistry.counter("riseup.sla.violations", "operation", "search");
        this.orderSlaViolations = meterRegistry.counter("riseup.sla.violations", "operation", "order_placement");
        this.portfolioSlaViolations = meterRegistry.counter("riseup.sla.violations", "operation", "portfolio");

        this.loginTimer = meterRegistry.timer("riseup.performance.timer", "operation", "login");
        this.dashboardTimer = meterRegistry.timer("riseup.performance.timer", "operation", "dashboard");
        this.searchTimer = meterRegistry.timer("riseup.performance.timer", "operation", "search");
        this.orderPlacementTimer = meterRegistry.timer("riseup.performance.timer", "operation", "order_placement");
        this.portfolioTimer = meterRegistry.timer("riseup.performance.timer", "operation", "portfolio");
        this.kafkaPublishTimer = meterRegistry.timer("riseup.performance.timer", "operation", "kafka_publish");
        this.redisQueryTimer = meterRegistry.timer("riseup.performance.timer", "operation", "redis_query");
    }

    public void recordLoginTime(long durationMs) {
        loginTimer.record(durationMs, TimeUnit.MILLISECONDS);
        if (durationMs > 300) {
            loginSlaViolations.increment();
        }
    }

    public void recordDashboardTime(long durationMs) {
        dashboardTimer.record(durationMs, TimeUnit.MILLISECONDS);
        if (durationMs > 500) {
            dashboardSlaViolations.increment();
        }
    }

    public void recordSearchTime(long durationMs) {
        searchTimer.record(durationMs, TimeUnit.MILLISECONDS);
        if (durationMs > 250) {
            searchSlaViolations.increment();
        }
    }

    public void recordOrderPlacementTime(long durationMs) {
        orderPlacementTimer.record(durationMs, TimeUnit.MILLISECONDS);
        if (durationMs > 400) {
            orderSlaViolations.increment();
        }
    }

    public void recordPortfolioTime(long durationMs) {
        portfolioTimer.record(durationMs, TimeUnit.MILLISECONDS);
        if (durationMs > 500) {
            portfolioSlaViolations.increment();
        }
    }

    public void recordKafkaPublishTime(long durationMs) {
        kafkaPublishTimer.record(durationMs, TimeUnit.MILLISECONDS);
    }

    public void recordRedisQueryTime(long durationMs) {
        redisQueryTimer.record(durationMs, TimeUnit.MILLISECONDS);
    }

    public double getAverageLatency(String operation) {
        Timer timer = meterRegistry.find("riseup.performance.timer").tag("operation", operation).timer();
        if (timer != null && timer.count() > 0) {
            return timer.mean(TimeUnit.MILLISECONDS);
        }
        return 0.0;
    }
}
