package com.riseup.backend.kafka.service;

import com.riseup.backend.kafka.event.BaseEvent;

public interface KafkaEventPublisher {
    void publish(BaseEvent event);
}
