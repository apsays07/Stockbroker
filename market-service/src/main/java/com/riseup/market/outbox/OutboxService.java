package com.riseup.market.outbox;

import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.market.entity.OutboxEvent;

import java.util.List;
import java.util.UUID;

public interface OutboxService {
    void createOutboxEvent(BaseEvent event);
    void publishPendingEvents(int batchSize, int maxBatches);
}
