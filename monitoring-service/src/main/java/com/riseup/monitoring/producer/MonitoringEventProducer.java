package com.riseup.monitoring.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class MonitoringEventProducer {

    private static final Logger log = LoggerFactory.getLogger(MonitoringEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    public MonitoringEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(String topic, String key, String payloadJson) {
        try {
            kafkaTemplate.send(topic, key, payloadJson);
            log.info("Published monitoring event to topic {} key {}", topic, key);
        } catch (Exception e) {
            log.error("Failed to publish monitoring event to topic {}: {}", topic, e.getMessage(), e);
            throw new RuntimeException("Kafka publish failed", e);
        }
    }
}
