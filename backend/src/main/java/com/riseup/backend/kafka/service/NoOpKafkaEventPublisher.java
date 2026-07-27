package com.riseup.backend.kafka.service;

import com.riseup.backend.kafka.event.BaseEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "false", matchIfMissing = true)
@Slf4j
public class NoOpKafkaEventPublisher implements KafkaEventPublisher {

    @Override
    public void publish(BaseEvent event) {
        log.debug("Kafka is disabled. Suppressing publish request for event: ID={}, Type={}", 
                event.getEventId(), event.getEventType());
    }
}
