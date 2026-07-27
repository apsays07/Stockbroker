package com.riseup.notification.health;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KafkaHealthIndicator implements HealthIndicator {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Override
    public Health health() {
        try {
            if (kafkaTemplate != null) {
                return Health.up()
                        .withDetail("kafkaBroker", "Connected")
                        .withDetail("consumerGroup", "notification-service-group")
                        .build();
            }
            return Health.down().withDetail("kafka", "KafkaTemplate unavailable").build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}
