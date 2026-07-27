package com.riseup.notification.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class NotificationMetrics {

    private final Counter sentCounter;
    private final Counter failedCounter;
    private final Counter dltCounter;
    private final MeterRegistry registry;

    public NotificationMetrics(MeterRegistry registry) {
        this.registry = registry;
        this.sentCounter = registry.counter("notification_sent_total");
        this.failedCounter = registry.counter("notification_failed_total");
        this.dltCounter = registry.counter("notification_dlt_published_total");
    }

    public void incrementSent(String channel, String category) {
        registry.counter("notification_sent_total", "channel", channel, "category", category).increment();
    }

    public void incrementFailed(String channel, String provider) {
        registry.counter("notification_failed_total", "channel", channel, "provider", provider).increment();
    }

    public void recordDeliveryLatency(String channel, String provider, long latencyMs) {
        Timer.builder("notification_delivery_latency_seconds")
                .tag("channel", channel)
                .tag("provider", provider)
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(registry)
                .record(latencyMs, TimeUnit.MILLISECONDS);
    }
}
