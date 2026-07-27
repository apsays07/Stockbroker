package com.riseup.users.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.users.domain.OutboxEvent;
import com.riseup.users.domain.OutboxStatus;
import com.riseup.users.repository.OutboxEventRepository;
import com.riseup.users.service.OutboxService;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxServiceImpl implements OutboxService {

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final Tracer tracer;

    @Override
    @Transactional
    public void saveEvent(String aggregateType, String aggregateId, String eventType, Object payload) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(payload);
            String traceId = null;
            String spanId = null;
            
            Span currentSpan = tracer.currentSpan();
            if (currentSpan != null && currentSpan.context() != null) {
                traceId = currentSpan.context().traceId();
                spanId = currentSpan.context().spanId();
            }

            OutboxEvent event = OutboxEvent.builder()
                    .id(UUID.randomUUID())
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .eventType(eventType)
                    .payload(jsonPayload)
                    .status(OutboxStatus.PENDING)
                    .createdAt(Instant.now())
                    .traceId(traceId)
                    .spanId(spanId)
                    .build();

            outboxRepository.save(event);
            log.debug("Saved outbox event: id={}, type={}", event.getId(), eventType);
        } catch (Exception e) {
            log.error("Failed to serialize outbox event payload", e);
            throw new RuntimeException("Outbox serialization failure", e);
        }
    }

    @Override
    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> pending = outboxRepository.findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        if (pending.isEmpty()) {
            return;
        }

        log.debug("Found {} pending outbox events to publish", pending.size());
        for (OutboxEvent event : pending) {
            try {
                // Dynamically route topic by eventType
                String topic = event.getEventType();
                
                // Parse payload back to event object for deserialization in consumer if needed, 
                // or send string payload directly. Since we are using standard Jackson serializer,
                // we can read it to a generic Map or keep it as JSON string.
                // Sending the raw JSON string or parsing it to matching class is preferred.
                // Let's parse the string back into generic object or map to send type-safe to kafkaTemplate.
                Object payloadObject = objectMapper.readValue(event.getPayload(), Object.class);

                kafkaTemplate.send(topic, event.getAggregateId(), payloadObject)
                        .whenComplete((result, ex) -> {
                            if (ex == null) {
                                updateStatus(event.getId(), OutboxStatus.PUBLISHED, null);
                            } else {
                                updateStatus(event.getId(), OutboxStatus.FAILED, ex.getMessage());
                            }
                        });
            } catch (Exception e) {
                log.error("Failed to publish outbox event: id={}", event.getId(), e);
                updateStatus(event.getId(), OutboxStatus.FAILED, e.getMessage());
            }
        }
    }

    private void updateStatus(UUID id, OutboxStatus status, String errorMsg) {
        try {
            outboxRepository.findById(id).ifPresent(event -> {
                event.setStatus(status);
                event.setProcessedAt(Instant.now());
                if (status == OutboxStatus.FAILED) {
                    int retry = event.getRetryCount() + 1;
                    event.setRetryCount(retry);
                    if (retry >= 3) {
                        log.error("Outbox event id={} reached max retries. Error: {}", id, errorMsg);
                    } else {
                        // Exponential backoff
                        long backoff = (long) Math.pow(2, retry);
                        event.setNextRetryAt(Instant.now().plusSeconds(backoff));
                        event.setStatus(OutboxStatus.PENDING); // Retry on next iteration
                    }
                }
                outboxRepository.save(event);
            });
        } catch (Exception e) {
            log.error("Failed to update outbox status for event id={}", id, e);
        }
    }
}
