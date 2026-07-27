package com.riseup.order.publisher;

import com.riseup.backend.kafka.event.BaseEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publish(String topic, String key, BaseEvent event) {
        log.info("Publishing event to Kafka: topic={}, key={}, event={}", topic, key, event.getClass().getSimpleName());
        kafkaTemplate.send(topic, key, event);
    }
}
