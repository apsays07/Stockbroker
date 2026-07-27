package com.riseup.backend.kafka.service;

import com.riseup.backend.kafka.domain.OutboxEvent;
import com.riseup.backend.kafka.event.BaseEvent;

import java.util.List;
import java.util.UUID;

public interface OutboxService {
    void createOutboxEvent(BaseEvent event);
    void publishPendingEvents(int batchSize);
    void retryFailedEvents(int batchSize);
    void retryEvent(UUID id);
    void republishEvent(UUID id);
    void retryAllFailedEvents();
    List<OutboxEvent> getAllEvents();
    List<OutboxEvent> getPendingEvents();
    List<OutboxEvent> getFailedEvents();
}
