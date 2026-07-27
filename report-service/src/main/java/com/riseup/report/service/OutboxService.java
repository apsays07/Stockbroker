package com.riseup.report.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.report.entity.OutboxEvent;
import com.riseup.report.entity.enums.OutboxStatus;
import com.riseup.report.repository.OutboxRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
public class OutboxService {

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OutboxService(OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void saveEvent(BaseEvent event, String aggregateType, String aggregateId) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .id(UUID.randomUUID().toString())
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .eventType(event.getEventType())
                    .payload(payload)
                    .status(OutboxStatus.PENDING)
                    .build();
            outboxRepository.save(outboxEvent);
            log.debug("Outbox event saved: type={}, aggregateId={}", event.getEventType(), aggregateId);
        } catch (Exception ex) {
            log.error("Failed to serialize outbox event: {}", ex.getMessage(), ex);
            throw new RuntimeException("Failed to save outbox event", ex);
        }
    }
}
