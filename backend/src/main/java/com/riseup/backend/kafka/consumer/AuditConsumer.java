package com.riseup.backend.kafka.consumer;

import com.riseup.backend.audit.domain.AuditLog;
import com.riseup.backend.audit.repository.AuditLogRepository;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.kafka.event.AuditEvent;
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

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class AuditConsumer {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final IdempotentConsumerService idempotencyService;

    @KafkaListener(
            topics = "audit-events",
            groupId = "riseup-audit-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        
        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker auditMarker = MarkerFactory.getMarker("AUDIT");
        log.info(auditMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"riseup-audit-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);


        if (value instanceof AuditEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }

                AuditLog auditLog = AuditLog.builder()
                        .user(event.getUserId() != null ? userRepository.findById(event.getUserId()).orElse(null) : null)
                        .actionType(event.getActionType())
                        .details(event.getDetails())
                        .description(event.getDescription())
                        .ipAddress(event.getIpAddress())
                        .browser(event.getBrowser())
                        .operatingSystem(event.getOperatingSystem())
                        .deviceName(event.getDeviceName())
                        .requestId(event.getRequestId())
                        .endpoint(event.getEndpoint())
                        .httpMethod(event.getHttpMethod())
                        .executionTimeMs(event.getExecutionTimeMs())
                        .executionCategory(event.getExecutionCategory())
                        .entityType(event.getEntityType())
                        .entityId(event.getEntityId())
                        .oldValue(event.getOldValue())
                        .newValue(event.getNewValue())
                        .status(event.getStatus())
                        .failureReason(event.getFailureReason())
                        .httpStatus(event.getHttpStatus())
                        .module(event.getModule())
                        .build();

                auditLogRepository.save(auditLog);
                log.info("Successfully recorded audit log asynchronously for event: {}", event.getEventId());

            } catch (Exception e) {
                log.error("Failed to process audit event: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else {
            log.warn("Unknown payload type in audit-events: {}", value);
        }

        ack.acknowledge();
    }
}
