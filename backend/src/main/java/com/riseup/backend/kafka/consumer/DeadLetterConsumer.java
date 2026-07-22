package com.riseup.backend.kafka.consumer;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditLog;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.repository.AuditLogRepository;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class DeadLetterConsumer {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final IdempotentConsumerService idempotencyService;

    @KafkaListener(
            topics = "outbox.dlq",
            groupId = "riseup-dlt-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        
        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker auditMarker = MarkerFactory.getMarker("AUDIT");
        log.info(auditMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"riseup-dlt-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);


        if (value instanceof BaseEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }

                // Retrieve DLT headers
                String origTopic = getHeaderString(record, "x-dlt-original-topic", "Unknown");
                String exceptionMsg = getHeaderString(record, "x-dlt-exception-message", "Unknown");

                String details = String.format("DLQ processing failure: Original Topic=%s, Exception=%s", 
                        origTopic, exceptionMsg);

                AuditLog auditLog = AuditLog.builder()
                        .user(event.getUserId() != null ? userRepository.findById(event.getUserId()).orElse(null) : null)
                        .actionType(AuditActionType.SYSTEM)
                        .details(details)
                        .description("Dead Letter Topic Recovery")
                        .status(AuditStatus.FAILED)
                        .failureReason(exceptionMsg)
                        .module(AuditModule.SYSTEM)
                        .build();

                auditLogRepository.save(auditLog);
                log.info("Successfully registered DLQ error in audit logs for event: {}", event.getEventId());

            } catch (Exception e) {
                log.error("Failed to store dead letter event details: {}", event.getEventId(), e);
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else {
            log.warn("Unknown payload type in dead letter events: {}", value);
        }

        ack.acknowledge();
    }

    private String getHeaderString(ConsumerRecord<?, ?> record, String headerName, String defaultValue) {
        org.apache.kafka.common.header.Header header = record.headers().lastHeader(headerName);
        if (header != null && header.value() != null) {
            return new String(header.value(), StandardCharsets.UTF_8);
        }
        return defaultValue;
    }
}
