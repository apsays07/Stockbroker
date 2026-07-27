package com.riseup.backend.kafka.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.domain.OutboxEvent;
import com.riseup.backend.kafka.domain.OutboxStatus;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.backend.kafka.repository.OutboxRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxEventProcessor {

    private final OutboxRepository outboxRepository;
    private final KafkaDirectPublisher kafkaDirectPublisher;
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;
    private final Tracer tracer;
    private final Propagator propagator;

    @Autowired
    @Lazy
    private OutboxEventProcessor self;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean processEvent(UUID id, int maxRetries, int retryDelaySeconds) {
        Optional<OutboxEvent> optionalEvent = outboxRepository.findByIdForUpdate(id);
        if (optionalEvent.isEmpty()) {
            log.debug("Outbox event is already locked by another node or processing, skipping ID: {}", id);
            return false;
        }

        OutboxEvent event = optionalEvent.get();
        if (event.getStatus() == OutboxStatus.PUBLISHED) {
            return false;
        }

        // Temporarily shift next retry window forward by 60s to prevent other scheduler runs from sweeping it in-flight
        event.setNextRetryAt(Instant.now().plusSeconds(60));
        outboxRepository.save(event);

        Timer.Sample sample = Timer.start(meterRegistry);
        try {
            Class<?> clazz = Class.forName(event.getEventClass());
            BaseEvent baseEvent = (BaseEvent) objectMapper.readValue(event.getPayload(), clazz);

            // Extract trace context from database headers
            Map<String, String> headersMap = Collections.emptyMap();
            if (event.getHeaders() != null && !event.getHeaders().isBlank()) {
                try {
                    headersMap = objectMapper.readValue(event.getHeaders(), Map.class);
                } catch (Exception ex) {
                    log.warn("Failed to parse outbox headers: {}", event.getHeaders(), ex);
                }
            }

            io.micrometer.tracing.Span childSpan = null;
            if (tracer != null && propagator != null && !headersMap.isEmpty()) {
                try {
                    io.micrometer.tracing.Span.Builder spanBuilder = propagator.extract(headersMap, Map::get);
                    childSpan = spanBuilder.name("Outbox Publish").start();
                } catch (Exception ex) {
                    log.warn("Failed to extract span context from outbox headers", ex);
                }
            }

            CompletableFuture<?> publishFuture;
            if (childSpan != null) {
                try (io.micrometer.tracing.Tracer.SpanInScope ws = tracer.withSpan(childSpan)) {
                    publishFuture = kafkaDirectPublisher.publish(baseEvent);
                } finally {
                    childSpan.end();
                }
            } else {
                publishFuture = kafkaDirectPublisher.publish(baseEvent);
            }

            publishFuture.whenComplete((result, ex) -> {
                if (ex != null) {
                    self.handlePublishError(id, maxRetries, retryDelaySeconds, ex);
                } else {
                    self.markAsPublished(id, sample);
                }
            });

            return true;
        } catch (Exception e) {
            self.handlePublishError(id, maxRetries, retryDelaySeconds, e);
            return false;
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markAsPublished(UUID id, Timer.Sample sample) {
        outboxRepository.findById(id).ifPresent(event -> {
            event.setStatus(OutboxStatus.PUBLISHED);
            event.setPublishedAt(Instant.now());
            event.setLastError(null);
            outboxRepository.save(event);
            sample.stop(meterRegistry.timer("outbox.publish.latency"));
            log.debug("Outbox event ID={} successfully marked as PUBLISHED.", id);
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handlePublishError(UUID id, int maxRetries, int retryDelaySeconds, Throwable e) {
        outboxRepository.findById(id).ifPresent(event -> {
            log.error("Failed to process and publish outbox event ID={}", id, e);
            int newRetryCount = event.getRetryCount() + 1;
            event.setRetryCount(newRetryCount);
            event.setLastError(e.getClass().getName() + ": " + e.getMessage());

            if (newRetryCount >= maxRetries) {
                event.setStatus(OutboxStatus.FAILED);
                event.setNextRetryAt(null);
                log.warn("Outbox event ID={} exceeded max retries. Marking as FAILED and routing to DLQ.", id);
                try {
                    Class<?> clazz = Class.forName(event.getEventClass());
                    BaseEvent baseEvent = (BaseEvent) objectMapper.readValue(event.getPayload(), clazz);
                    kafkaDirectPublisher.sendToDlq(baseEvent, event.getEventType(), newRetryCount, e);
                } catch (Exception dlqEx) {
                    log.error("Failed to route event ID={} to DLQ", id, dlqEx);
                }
            } else {
                event.setStatus(OutboxStatus.FAILED);
                long backoffSeconds = (long) retryDelaySeconds * (long) Math.pow(2, newRetryCount - 1);
                event.setNextRetryAt(Instant.now().plusSeconds(backoffSeconds));
                log.info("Scheduled retry for event ID={} at {} (Retry Count: {})", id, event.getNextRetryAt(), newRetryCount);
            }
            outboxRepository.save(event);
        });
    }
}
