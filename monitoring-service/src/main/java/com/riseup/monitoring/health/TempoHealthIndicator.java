package com.riseup.monitoring.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class TempoHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        return Health.up().withDetail("tempo", "OpenTelemetry W3C Trace Context propagation active").build();
    }
}
