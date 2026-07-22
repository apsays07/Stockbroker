package com.riseup.backend.kafka.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.config.OutboxProperties;
import com.riseup.backend.kafka.domain.OutboxEvent;
import com.riseup.backend.kafka.domain.OutboxStatus;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.backend.kafka.repository.OutboxRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxServiceImpl implements OutboxService {

    private final OutboxRepository outboxRepository;
    private final OutboxProperties outboxProperties;
    private final OutboxEventProcessor outboxEventProcessor;
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;
    private final Tracer tracer;
    private final Propagator propagator;

    @PostConstruct
    public void registerMetrics() {
        meterRegistry.gauge("outbox_events_pending", this, 
                service -> service.outboxRepository.countByStatus(OutboxStatus.PENDING));

        meterRegistry.gauge("outbox_events_oldest_age_seconds", this, 
                service -> {
                    Optional<OutboxEvent> oldest = service.outboxRepository.findOldestPendingEvent();
                    if (oldest.isPresent()) {
                        return Duration.between(oldest.get().getCreatedAt(), Instant.now()).toSeconds();
                    }
                    return 0L;
                });
    }

    @Override
    @Transactional
    public void createOutboxEvent(BaseEvent event) {
        try {
            String key = determinePartitionKey(event);
            String aggregateType = determineAggregateType(event);

            if (event.getCorrelationId() == null || event.getCorrelationId().isBlank()) {
                String mdcCorr = MDC.get("correlationId");
                event.setCorrelationId(mdcCorr != null ? mdcCorr : UUID.randomUUID().toString());
            }
            
            String currentTraceId = null;
            if (tracer != null && tracer.currentSpan() != null) {
                currentTraceId = tracer.currentSpan().context().traceId();
            }
            if (currentTraceId == null || currentTraceId.isBlank()) {
                String mdcTrace = MDC.get("requestId");
                currentTraceId = mdcTrace != null ? mdcTrace : UUID.randomUUID().toString();
            }
            event.setTraceId(currentTraceId);

            String payloadJson = objectMapper.writeValueAsString(event);

            Map<String, String> headersMap = new HashMap<>();
            headersMap.put("correlationId", event.getCorrelationId());
            headersMap.put("traceId", event.getTraceId());
            headersMap.put("eventId", event.getEventId());
            
            if (tracer != null && propagator != null && tracer.currentSpan() != null) {
                propagator.inject(tracer.currentSpan().context(), headersMap, Map::put);
            }
            
            String headersJson = objectMapper.writeValueAsString(headersMap);

            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .id(UUID.fromString(event.getEventId()))
                    .aggregateId(key)
                    .aggregateType(aggregateType)
                    .eventType(event.getEventType())
                    .eventClass(event.getClass().getName())
                    .payload(payloadJson)
                    .headers(headersJson)
                    .status(OutboxStatus.PENDING)
                    .build();

            outboxRepository.save(outboxEvent);
            log.debug("Created outbox event in DB: ID={}, Type={}", event.getEventId(), event.getEventType());
        } catch (Exception e) {
            log.error("Failed to create outbox event for event ID={}", event.getEventId(), e);
            throw new RuntimeException("Failed to save outbox event", e);
        }
    }

    @Override
    public void publishPendingEvents(int batchSize) {
        List<UUID> pendingIds = outboxRepository.findPendingEventIds(batchSize);
        int successCount = 0;
        for (UUID id : pendingIds) {
            boolean success = outboxEventProcessor.processEvent(id, outboxProperties.getMaxRetries(), outboxProperties.getRetryDelaySeconds());
            if (success) {
                successCount++;
            }
        }
        if (!pendingIds.isEmpty() && log.isDebugEnabled()) {
            log.debug("Published pending outbox events batch: {}/{} processed successfully.", successCount, pendingIds.size());
        }
    }

    @Override
    public void retryFailedEvents(int batchSize) {
        List<UUID> retryableIds = outboxRepository.findRetryableEventIds(
                outboxProperties.getMaxRetries(), 
                Instant.now(), 
                batchSize
        );
        int successCount = 0;
        for (UUID id : retryableIds) {
            Timer.Sample sample = Timer.start(meterRegistry);
            boolean success = outboxEventProcessor.processEvent(id, outboxProperties.getMaxRetries(), outboxProperties.getRetryDelaySeconds());
            if (success) {
                successCount++;
                sample.stop(meterRegistry.timer("outbox.retry.latency"));
            }
        }
        if (!retryableIds.isEmpty() && log.isDebugEnabled()) {
            log.debug("Retried failed outbox events batch: {}/{} processed successfully.", successCount, retryableIds.size());
        }
    }

    @Override
    @Transactional
    public void retryEvent(UUID id) {
        OutboxEvent event = outboxRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Outbox event not found with ID: " + id));
        if (event.getStatus() == OutboxStatus.PUBLISHED) {
            throw new IllegalStateException("Event is already published");
        }
        event.setRetryCount(0);
        event.setNextRetryAt(Instant.now());
        event.setStatus(OutboxStatus.FAILED);
        outboxRepository.save(event);
        log.info("Reset outbox event for retry: {}", id);
    }

    @Override
    @Transactional
    public void republishEvent(UUID id) {
        OutboxEvent event = outboxRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Outbox event not found with ID: " + id));
        event.setStatus(OutboxStatus.PENDING);
        event.setRetryCount(0);
        event.setNextRetryAt(null);
        event.setPublishedAt(null);
        outboxRepository.save(event);
        log.info("Reset outbox event to PENDING for republish: {}", id);
    }

    @Override
    @Transactional
    public void retryAllFailedEvents() {
        List<OutboxEvent> failedEvents = outboxRepository.findByStatus(OutboxStatus.FAILED);
        for (OutboxEvent event : failedEvents) {
            event.setRetryCount(0);
            event.setNextRetryAt(Instant.now());
        }
        outboxRepository.saveAll(failedEvents);
        log.info("Queued all {} failed outbox events for retry.", failedEvents.size());
    }

    @Override
    public List<OutboxEvent> getAllEvents() {
        return outboxRepository.findAll();
    }

    @Override
    public List<OutboxEvent> getPendingEvents() {
        return outboxRepository.findByStatus(OutboxStatus.PENDING);
    }

    @Override
    public List<OutboxEvent> getFailedEvents() {
        return outboxRepository.findByStatus(OutboxStatus.FAILED);
    }

    private String determinePartitionKey(BaseEvent event) {
        if (event instanceof com.riseup.backend.kafka.event.OrderPlacedEvent e) {
            if (e.getOrderId() != null) return e.getOrderId().toString();
        }
        if (event instanceof com.riseup.backend.kafka.event.OrderExecutedEvent e) {
            if (e.getOrderId() != null) return e.getOrderId().toString();
        }
        if (event instanceof com.riseup.backend.kafka.event.OrderCancelledEvent e) {
            if (e.getOrderId() != null) return e.getOrderId().toString();
        }
        if (event.getUserId() != null) {
            return event.getUserId().toString();
        }
        return event.getEventId();
    }

    private String determineAggregateType(BaseEvent event) {
        if (event.getEventType() != null && event.getEventType().contains(".")) {
            return event.getEventType().split("\\.")[0];
        }
        return event.getClass().getSimpleName().replace("Event", "");
    }
}
