package com.riseup.monitoring.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaHealthIndicator implements HealthIndicator {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaHealthIndicator(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public Health health() {
        try {
            boolean isHealthy = kafkaTemplate.getProducerFactory() != null;
            return isHealthy ? Health.up().withDetail("kafka", "Broker reachable").build()
                             : Health.down().withDetail("kafka", "Producer factory null").build();
        } catch (Exception e) {
            return Health.down(e).withDetail("kafka", e.getMessage()).build();
        }
    }
}
