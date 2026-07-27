package com.riseup.backend.kafka.repository;

import com.riseup.backend.kafka.domain.OutboxEvent;
import com.riseup.backend.kafka.domain.OutboxStatus;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

public class OutboxRepositoryTests {

    @Test
    public void testOutboxEventEntityBuilderAndAccessors() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        OutboxEvent event = OutboxEvent.builder()
                .id(id)
                .aggregateId("123")
                .aggregateType("Order")
                .eventType("order.placed")
                .eventClass("com.riseup.backend.kafka.event.OrderPlacedEvent")
                .payload("{\"orderId\":123}")
                .headers("{\"traceId\":\"abc\"}")
                .status(OutboxStatus.PENDING)
                .retryCount(0)
                .version(1L)
                .createdAt(now)
                .build();

        assertEquals(id, event.getId());
        assertEquals("123", event.getAggregateId());
        assertEquals("Order", event.getAggregateType());
        assertEquals("order.placed", event.getEventType());
        assertEquals("com.riseup.backend.kafka.event.OrderPlacedEvent", event.getEventClass());
        assertEquals("{\"orderId\":123}", event.getPayload());
        assertEquals("{\"traceId\":\"abc\"}", event.getHeaders());
        assertEquals(OutboxStatus.PENDING, event.getStatus());
        assertEquals(0, event.getRetryCount());
        assertEquals(1L, event.getVersion());
        assertEquals(now, event.getCreatedAt());
    }
}
