package com.riseup.report.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class WorkerPoolHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        return Health.up()
                .withDetail("workerPool", "PriorityReportDispatcher")
                .withDetail("status", "ACTIVE")
                .build();
    }
}
