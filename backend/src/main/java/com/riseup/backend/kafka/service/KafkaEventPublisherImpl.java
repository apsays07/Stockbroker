package com.riseup.backend.kafka.service;

import com.riseup.backend.kafka.event.BaseEvent;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@Slf4j
public class KafkaEventPublisherImpl implements KafkaEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final Counter successCounter;
    private final Counter failureCounter;

    public KafkaEventPublisherImpl(KafkaTemplate<String, Object> kafkaTemplate, MeterRegistry meterRegistry) {
        this.kafkaTemplate = kafkaTemplate;
        this.successCounter = meterRegistry.counter("kafka.published.success");
        this.failureCounter = meterRegistry.counter("kafka.published.failure");
    }

    @Override
    public void publish(BaseEvent event) {
        try {
            if (event.getCorrelationId() == null || event.getCorrelationId().isBlank()) {
                String mdccId = MDC.get("correlationId");
                event.setCorrelationId(mdccId != null ? mdccId : UUID.randomUUID().toString());
            }
            if (event.getTraceId() == null || event.getTraceId().isBlank()) {
                String mdcTrace = MDC.get("requestId");
                event.setTraceId(mdcTrace != null ? mdcTrace : UUID.randomUUID().toString());
            }

            String topic = determineTopic(event.getEventType());
            String key = determinePartitionKey(event);

            ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, event);
            if (event.getCorrelationId() != null) {
                record.headers().add("correlationId", event.getCorrelationId().getBytes(StandardCharsets.UTF_8));
            }
            if (event.getTraceId() != null) {
                record.headers().add("traceId", event.getTraceId().getBytes(StandardCharsets.UTF_8));
            }

            CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(record);
            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    failureCounter.increment();
                    log.error("Failed to publish event asynchronously: ID={}, Type={}, Topic={}", 
                            event.getEventId(), event.getEventType(), topic, ex);
                } else {
                    successCounter.increment();
                    log.info("Asynchronously published event: ID={}, Type={}, Topic={}, Partition={}, Offset={}",
                            event.getEventId(), event.getEventType(), topic,
                            result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                }
            });

        } catch (Exception e) {
            failureCounter.increment();
            log.error("Swallowed exception to prevent interrupting primary transaction on event: ID={}, Type={}", 
                    event.getEventId(), event.getEventType(), e);
        }
    }

    private String determineTopic(String eventType) {
        if (eventType == null) return "dead-letter-events";
        if (eventType.startsWith("user.")) return "user-events";
        if (eventType.startsWith("order.")) return "order-events";
        if (eventType.startsWith("wallet.")) return "wallet-events";
        if (eventType.startsWith("portfolio.")) return "portfolio-events";
        if (eventType.startsWith("watchlist.")) return "watchlist-events";
        if (eventType.startsWith("notification.")) return "notification-events";
        if (eventType.startsWith("audit.")) return "audit-events";
        if (eventType.startsWith("market.")) return "market-events";
        return "dead-letter-events";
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
}
