package com.riseup.backend.kafka;

import com.riseup.backend.audit.domain.AuditLog;
import com.riseup.backend.audit.repository.AuditLogRepository;
import com.riseup.backend.kafka.consumer.DeadLetterConsumer;
import com.riseup.backend.kafka.event.OrderPlacedEvent;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeadLetterTests {

    @Mock
    private AuditLogRepository auditLogRepository;

    @Mock
    private IdempotentConsumerService idempotencyService;

    @Mock
    private Acknowledgment acknowledgment;

    @InjectMocks
    private DeadLetterConsumer deadLetterConsumer;

    @Test
    public void testConsumeDeadLetterEventRecordsAuditFailure() {
        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .userId(null)
                .eventId("event-err")
                .eventType("order.placed")
                .build();

        ConsumerRecord<String, Object> record = new ConsumerRecord<>("dead-letter-events", 0, 0L, "key", event);
        record.headers().add(new RecordHeader("x-dlt-original-topic", "order-events".getBytes(StandardCharsets.UTF_8)));
        record.headers().add(new RecordHeader("x-dlt-exception-message", "Database constraint violation".getBytes(StandardCharsets.UTF_8)));

        when(idempotencyService.checkAndMarkProcessed(anyString())).thenReturn(false);

        deadLetterConsumer.consume(record, acknowledgment);

        ArgumentCaptor<AuditLog> auditCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository, times(1)).save(auditCaptor.capture());

        AuditLog saved = auditCaptor.getValue();
        assertEquals("Database constraint violation", saved.getFailureReason());
        verify(acknowledgment, times(1)).acknowledge();
    }
}
