package com.riseup.backend.kafka.service;

import com.riseup.backend.kafka.event.BaseEvent;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
@Primary
public class OutboxEventPublisherImpl implements KafkaEventPublisher {

    private final OutboxService outboxService;

    public OutboxEventPublisherImpl(OutboxService outboxService) {
        this.outboxService = outboxService;
    }

    @Override
    public void publish(BaseEvent event) {
        outboxService.createOutboxEvent(event);
    }
}
