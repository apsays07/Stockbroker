package com.riseup.users.service;

import com.riseup.users.domain.OutboxEvent;

public interface OutboxService {
    void saveEvent(String aggregateType, String aggregateId, String eventType, Object payload);
    void publishPendingEvents();
}
