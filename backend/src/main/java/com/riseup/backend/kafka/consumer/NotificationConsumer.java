package com.riseup.backend.kafka.consumer;

import com.riseup.backend.email.service.EmailService;
import com.riseup.backend.email.service.SmsPublisher;
import com.riseup.backend.kafka.event.EmailNotificationEvent;
import com.riseup.backend.kafka.event.PushNotificationEvent;
import com.riseup.backend.kafka.event.SmsNotificationEvent;
import com.riseup.backend.kafka.event.PortfolioUpdatedEvent;
import com.riseup.backend.kafka.event.NotificationSentEvent;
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
public class NotificationConsumer {

    private final EmailService emailService;
    private final SmsPublisher smsPublisher;
    private final IdempotentConsumerService idempotencyService;
    private final com.riseup.backend.saga.service.OrderSagaManager sagaManager;
    private final com.riseup.backend.saga.repository.SagaStepRepository sagaStepRepository;

    @KafkaListener(
            topics = {"notification.events", "portfolio.events"},
            groupId = "riseup-notification-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        
        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker businessMarker = MarkerFactory.getMarker("BUSINESS");
        log.info(businessMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"riseup-notification-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);


        if (value instanceof EmailNotificationEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }
                
                // Dispatch template-based email or general emails based on template name
                try {
                    if ("WELCOME".equals(event.getTemplateName())) {
                        emailService.sendEmail(); // standard dummy email from step 7 config
                    } else {
                        emailService.sendEmail();
                    }
                } catch (Exception ex) {
                    throw new RuntimeException("Email sending failed", ex);
                }
                log.info("Processed email notification event successfully: {}", event.getEventId());
            } catch (Exception e) {
                log.error("Failed to process email event: {}", event.getEventId(), e);
                throw e; // rethrow to invoke Spring Kafka's retry and DLQ logic
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else if (value instanceof SmsNotificationEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }
                smsPublisher.sendSms(event.getPhoneNumber(), event.getMessage());
                log.info("Processed SMS notification event successfully: {}", event.getEventId());
            } catch (Exception e) {
                log.error("Failed to process SMS event: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else if (value instanceof PushNotificationEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }
                log.info("Mock processing push notification: Title={}, Message={}", event.getTitle(), event.getMessage());
            } catch (Exception e) {
                log.error("Failed to process push event: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else if (value instanceof PortfolioUpdatedEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }

                log.info("Sending notifications for successful saga, portfolio updated for symbol={}", event.getSymbol());
                sagaManager.updateSagaState(event.getCorrelationId(), "SEND_NOTIFICATION", "IN_PROGRESS");
                
                try {
                    emailService.sendEmail();
                    sagaManager.updateSagaState(event.getCorrelationId(), "SEND_NOTIFICATION", "COMPLETED");
                    
                    sagaManager.publishNextEvent(NotificationSentEvent.builder()
                            .sagaId(event.getCorrelationId())
                            .correlationId(event.getCorrelationId())
                            .userId(event.getUserId())
                            .orderId(event.getOrderId())
                            .orderReference(event.getOrderReference())
                            .notificationType("EMAIL")
                            .eventType("notification.sent")
                            .build());
                } catch (Exception ex) {
                    log.error("Failed to send notification for saga {}", event.getCorrelationId(), ex);
                    com.riseup.backend.saga.domain.SagaStep step = sagaStepRepository.findBySagaIdAndStepName(event.getCorrelationId(), "SEND_NOTIFICATION").orElse(null);
                    int retries = step != null ? step.getRetries() : 0;
                    if (retries < 3) {
                        sagaManager.incrementSagaRetry(event.getCorrelationId());
                        if (step != null) {
                            step.setRetries(retries + 1);
                            sagaStepRepository.save(step);
                        }
                        throw new RuntimeException("Retry sending notification", ex);
                    } else {
                        sagaManager.updateSagaState(event.getCorrelationId(), "SEND_NOTIFICATION", "COMPLETED");
                        sagaManager.publishNextEvent(NotificationSentEvent.builder()
                                .sagaId(event.getCorrelationId())
                                .correlationId(event.getCorrelationId())
                                .userId(event.getUserId())
                                .orderId(event.getOrderId())
                                .orderReference(event.getOrderReference())
                                .notificationType("EMAIL_FALLBACK")
                                .eventType("notification.sent")
                                .build());
                    }
                }
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else {
            log.warn("Unknown payload type in notification-events: {}", value);
        }

        ack.acknowledge();
    }
}
