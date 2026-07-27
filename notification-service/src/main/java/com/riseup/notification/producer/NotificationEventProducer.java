package com.riseup.notification.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventProducer {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;

    public NotificationEventProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(String topic, String key, String payloadJson) {
        try {
            kafkaTemplate.send(topic, key, payloadJson);
            log.info("Published notification event to topic {} key {}", topic, key);
        } catch (Exception e) {
            log.error("Failed to publish notification event to topic {}: {}", topic, e.getMessage(), e);
            throw new RuntimeException("Kafka publish failed", e);
        }
    }
}
