package com.riseup.order.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.order.entity.OutboxEvent;
import com.riseup.order.entity.OutboxStatus;
import com.riseup.order.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxService {

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void saveEvent(BaseEvent event, String aggregateType, String aggregateId) {
        try {
            UUID eventId = UUID.fromString(event.getEventId());
            String payloadJson = objectMapper.writeValueAsString(event);
            
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .id(eventId)
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .eventType(event.getEventType())
                    .eventClass(event.getClass().getName())
                    .payload(payloadJson)
                    .status(OutboxStatus.PENDING)
                    .createdAt(Instant.now())
                    .build();

            outboxRepository.save(outboxEvent);
            log.debug("Saved event to outbox: id={}, type={}", eventId, event.getEventType());
        } catch (Exception e) {
            log.error("Failed to save event to outbox", e);
            throw new RuntimeException("Outbox persist failed", e);
        }
    }
}
