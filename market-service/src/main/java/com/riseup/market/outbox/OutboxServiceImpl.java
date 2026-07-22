package com.riseup.market.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.market.entity.OutboxEvent;
import com.riseup.market.entity.OutboxStatus;
import com.riseup.market.kafka.producer.MarketEventPublisher;
import com.riseup.market.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxServiceImpl implements OutboxService {

    private final OutboxRepository outboxRepository;
    private final MarketEventPublisher marketEventPublisher;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public void createOutboxEvent(BaseEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .id(UUID.fromString(event.getEventId()))
                    .aggregateType(event.getClass().getSimpleName())
                    .aggregateId(event.getUserId() != null ? event.getUserId().toString() : event.getEventId())
                    .eventType(event.getEventType())
                    .eventClass(event.getClass().getName())
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();

            outboxRepository.save(outboxEvent);
            log.debug("Outbox event created successfully: eventId={}, type={}", event.getEventId(), event.getEventType());
        } catch (Exception e) {
            log.error("Failed to serialize outbox event payload: eventId={}", event.getEventId(), e);
            throw new RuntimeException("Outbox creation failed", e);
        }
    }

    @Override
    public void publishPendingEvents(int batchSize, int maxBatches) {
        log.debug("Starting outbox processing cycle: batchSize={}, maxBatches={}", batchSize, maxBatches);

        int processedBatches = 0;
        boolean hasMoreEvents = true;

        while (hasMoreEvents && processedBatches < maxBatches) {
            List<UUID> pendingIds = outboxRepository.findPendingEventIds(batchSize);
            List<UUID> retryableIds = outboxRepository.findRetryableEventIds(5, Instant.now(), batchSize - pendingIds.size());
            
            pendingIds.addAll(retryableIds);

            if (pendingIds.isEmpty()) {
                hasMoreEvents = false;
                log.debug("No pending outbox events found. Cycle finished.");
                break;
            }

            log.info("Processing outbox batch {} of size {} events", processedBatches + 1, pendingIds.size());
            for (UUID eventId : pendingIds) {
                // Process each event in a separate short transaction to avoid holding locks
                processSingleEventTransactionally(eventId);
            }

            processedBatches++;
            if (pendingIds.size() < batchSize) {
                hasMoreEvents = false; // Last batch was partially filled, meaning queue is drained
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processSingleEventTransactionally(UUID eventId) {
        outboxRepository.findByIdForUpdate(eventId).ifPresent(event -> {
            try {
                // De-serialize payload to construct concrete event type
                Class<?> eventClass = Class.forName(event.getEventClass());
                BaseEvent baseEvent = (BaseEvent) objectMapper.readValue(event.getPayload(), eventClass);

                // Publish payload via our event publisher
                marketEventPublisher.publish(baseEvent);

                // Mark published successfully
                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
                outboxRepository.save(event);
                log.debug("Outbox event published and updated to PUBLISHED: {}", eventId);

            } catch (Exception e) {
                log.error("Failed to process and publish outbox event: {}", eventId, e);
                event.setRetryCount(event.getRetryCount() + 1);
                event.setStatus(OutboxStatus.FAILED);
                event.setNextRetryAt(Instant.now().plusSeconds(30L * event.getRetryCount()));
                event.setLastError(e.getMessage());
                outboxRepository.save(event);
            }
        });
    }
}
