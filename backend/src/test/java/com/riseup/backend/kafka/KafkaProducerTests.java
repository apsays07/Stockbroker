package com.riseup.backend.kafka;

import com.riseup.backend.kafka.event.OrderPlacedEvent;
import com.riseup.backend.kafka.service.KafkaEventPublisherImpl;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class KafkaProducerTests {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Mock
    private MeterRegistry meterRegistry;

    @Mock
    private Counter counter;

    private KafkaEventPublisherImpl publisher;

    @BeforeEach
    public void setUp() {
        when(meterRegistry.counter(anyString())).thenReturn(counter);
        publisher = new KafkaEventPublisherImpl(kafkaTemplate, meterRegistry);
    }

    @Test
    public void testPublishEventAttachesHeaders() {
        OrderPlacedEvent event = OrderPlacedEvent.builder()
                .userId(UUID.randomUUID())
                .eventType("order.placed")
                .orderId(123L)
                .orderReference("REF-123")
                .symbol("INFY")
                .quantity(10)
                .price(BigDecimal.valueOf(1500))
                .status("PENDING")
                .build();

        CompletableFuture<SendResult<String, Object>> future = CompletableFuture.completedFuture(mock(SendResult.class));
        when(kafkaTemplate.send(any(ProducerRecord.class))).thenReturn(future);

        publisher.publish(event);

        ArgumentCaptor<ProducerRecord<String, Object>> captor = ArgumentCaptor.forClass(ProducerRecord.class);
        verify(kafkaTemplate).send(captor.capture());
        
        ProducerRecord<String, Object> record = captor.getValue();
        assertEquals("order-events", record.topic());
        assertEquals("123", record.key());
        assertNotNull(record.headers().lastHeader("correlationId"));
        assertNotNull(record.headers().lastHeader("traceId"));
    }
}
