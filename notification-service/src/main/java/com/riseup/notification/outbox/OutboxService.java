package com.riseup.notification.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.notification.entity.OutboxEvent;
import com.riseup.notification.entity.enums.OutboxStatus;
import com.riseup.notification.repository.OutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class OutboxService {

    private static final Logger log = LoggerFactory.getLogger(OutboxService.class);

    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OutboxService(OutboxRepository outboxRepository, ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void saveEvent(String aggregateType, String aggregateId, String eventType, Object payloadObj) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payloadObj);
            OutboxEvent event = OutboxEvent.builder()
                    .id("evt-" + UUID.randomUUID().toString())
                    .aggregateType(aggregateType)
                    .aggregateId(aggregateId)
                    .eventType(eventType)
                    .payload(payloadJson)
                    .status(OutboxStatus.PENDING)
                    .build();
            outboxRepository.save(event);
            log.info("Saved outbox event {} for aggregate {}", eventType, aggregateId);
        } catch (Exception e) {
            log.error("Failed to serialize and save outbox event {}: {}", eventType, e.getMessage(), e);
            throw new RuntimeException("Outbox persistence failure", e);
        }
    }
}
