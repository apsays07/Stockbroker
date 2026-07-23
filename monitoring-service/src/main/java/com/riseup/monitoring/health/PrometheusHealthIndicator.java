package com.riseup.monitoring.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class PrometheusHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        return Health.up().withDetail("prometheus", "Micrometer Prometheus TSDB export active").build();
    }
}
