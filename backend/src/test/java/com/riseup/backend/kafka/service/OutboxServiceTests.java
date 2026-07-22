package com.riseup.backend.kafka.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.config.OutboxProperties;
import com.riseup.backend.kafka.domain.OutboxEvent;
import com.riseup.backend.kafka.domain.OutboxStatus;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.backend.kafka.repository.OutboxRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OutboxServiceTests {

    @Mock
    private OutboxRepository outboxRepository;

    @Mock(lenient = true)
    private OutboxProperties outboxProperties;

    @Mock
    private OutboxEventProcessor outboxEventProcessor;

    @Mock
    private ObjectMapper objectMapper;

    private final MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @Mock
    private io.micrometer.tracing.Tracer tracer;

    @Mock
    private io.micrometer.tracing.propagation.Propagator propagator;

    private OutboxServiceImpl outboxService;

    @BeforeEach
    public void setUp() {
        outboxService = new OutboxServiceImpl(outboxRepository, outboxProperties, outboxEventProcessor, objectMapper, meterRegistry, tracer, propagator);
    }

    @Test
    public void testCreateOutboxEvent_Success() throws Exception {
        BaseEvent event = mock(BaseEvent.class);
        when(event.getEventId()).thenReturn(UUID.randomUUID().toString());
        when(event.getEventType()).thenReturn("order.placed");
        when(event.getCorrelationId()).thenReturn("corr-123");
        when(event.getTraceId()).thenReturn("trace-123");

        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        outboxService.createOutboxEvent(event);

        verify(outboxRepository, times(1)).save(any(OutboxEvent.class));
    }

    @Test
    public void testPublishPendingEvents() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        when(outboxProperties.getBatchSize()).thenReturn(10);
        when(outboxProperties.getMaxRetries()).thenReturn(5);
        when(outboxProperties.getRetryDelaySeconds()).thenReturn(30);
        when(outboxRepository.findPendingEventIds(10)).thenReturn(Arrays.asList(id1, id2));

        when(outboxEventProcessor.processEvent(eq(id1), anyInt(), anyInt())).thenReturn(true);
        when(outboxEventProcessor.processEvent(eq(id2), anyInt(), anyInt())).thenReturn(false);

        outboxService.publishPendingEvents(10);

        verify(outboxEventProcessor, times(1)).processEvent(id1, 5, 30);
        verify(outboxEventProcessor, times(1)).processEvent(id2, 5, 30);
    }

    @Test
    public void testRetryFailedEvents() {
        UUID id1 = UUID.randomUUID();
        when(outboxProperties.getBatchSize()).thenReturn(10);
        when(outboxProperties.getMaxRetries()).thenReturn(5);
        when(outboxProperties.getRetryDelaySeconds()).thenReturn(30);
        when(outboxRepository.findRetryableEventIds(eq(5), any(Instant.class), eq(10))).thenReturn(Collections.singletonList(id1));

        when(outboxEventProcessor.processEvent(eq(id1), anyInt(), anyInt())).thenReturn(true);

        outboxService.retryFailedEvents(10);

        verify(outboxEventProcessor, times(1)).processEvent(id1, 5, 30);
    }

    @Test
    public void testRetryEvent() {
        UUID id = UUID.randomUUID();
        OutboxEvent event = OutboxEvent.builder()
                .id(id)
                .status(OutboxStatus.FAILED)
                .retryCount(3)
                .build();

        when(outboxRepository.findById(id)).thenReturn(Optional.of(event));

        outboxService.retryEvent(id);

        assertEquals(0, event.getRetryCount());
        assertEquals(OutboxStatus.FAILED, event.getStatus());
        assertNotNull(event.getNextRetryAt());
        verify(outboxRepository, times(1)).save(event);
    }

    @Test
    public void testRepublishEvent() {
        UUID id = UUID.randomUUID();
        OutboxEvent event = OutboxEvent.builder()
                .id(id)
                .status(OutboxStatus.PUBLISHED)
                .retryCount(3)
                .build();

        when(outboxRepository.findById(id)).thenReturn(Optional.of(event));

        outboxService.republishEvent(id);

        assertEquals(0, event.getRetryCount());
        assertEquals(OutboxStatus.PENDING, event.getStatus());
        assertNull(event.getNextRetryAt());
        verify(outboxRepository, times(1)).save(event);
    }

    @Test
    public void testRetryAllFailedEvents() {
        OutboxEvent event1 = OutboxEvent.builder().status(OutboxStatus.FAILED).retryCount(3).build();
        OutboxEvent event2 = OutboxEvent.builder().status(OutboxStatus.FAILED).retryCount(2).build();

        when(outboxRepository.findByStatus(OutboxStatus.FAILED)).thenReturn(Arrays.asList(event1, event2));

        outboxService.retryAllFailedEvents();

        assertEquals(0, event1.getRetryCount());
        assertEquals(0, event2.getRetryCount());
        assertNotNull(event1.getNextRetryAt());
        assertNotNull(event2.getNextRetryAt());
        verify(outboxRepository, times(1)).saveAll(anyList());
    }
}
