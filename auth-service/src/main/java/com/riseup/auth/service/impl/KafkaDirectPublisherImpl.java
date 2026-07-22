package com.riseup.auth.service.impl;

import com.riseup.auth.service.KafkaDirectPublisher;
import com.riseup.backend.kafka.event.BaseEvent;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

@Service
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@Slf4j
public class KafkaDirectPublisherImpl implements KafkaDirectPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final Counter successCounter;
    private final Counter failureCounter;
    private final io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry circuitBreakerRegistry;
    private final io.github.resilience4j.retry.RetryRegistry retryRegistry;
    private final java.util.concurrent.ScheduledExecutorService scheduledExecutorService = 
            java.util.concurrent.Executors.newSingleThreadScheduledExecutor();

    public KafkaDirectPublisherImpl(
            KafkaTemplate<String, Object> kafkaTemplate, 
            MeterRegistry meterRegistry,
            io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry circuitBreakerRegistry,
            io.github.resilience4j.retry.RetryRegistry retryRegistry) {
        this.kafkaTemplate = kafkaTemplate;
        this.successCounter = meterRegistry.counter("kafka.published.success");
        this.failureCounter = meterRegistry.counter("kafka.published.failure");
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.retryRegistry = retryRegistry;
    }

    @jakarta.annotation.PreDestroy
    public void shutdownExecutor() {
        scheduledExecutorService.shutdown();
    }

    @Override
    public CompletableFuture<SendResult<String, Object>> publish(BaseEvent event) {
        String topic = determineTopic(event.getEventType());
        String key = determinePartitionKey(event);
        String aggregateId = key;
        String aggregateType = determineAggregateType(event);

        ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, event);

        record.headers().add("eventId", event.getEventId().getBytes(StandardCharsets.UTF_8));
        if (aggregateId != null) {
            record.headers().add("aggregateId", aggregateId.getBytes(StandardCharsets.UTF_8));
        }
        if (aggregateType != null) {
            record.headers().add("aggregateType", aggregateType.getBytes(StandardCharsets.UTF_8));
        }
        if (event.getTraceId() != null) {
            record.headers().add("traceId", event.getTraceId().getBytes(StandardCharsets.UTF_8));
        }
        if (event.getCorrelationId() != null) {
            record.headers().add("correlationId", event.getCorrelationId().getBytes(StandardCharsets.UTF_8));
        }

        io.github.resilience4j.circuitbreaker.CircuitBreaker circuitBreaker = 
                circuitBreakerRegistry.circuitBreaker("kafkaProducer");
        io.github.resilience4j.retry.Retry retry = 
                retryRegistry.retry("kafkaPublisher");

        java.util.function.Supplier<java.util.concurrent.CompletionStage<SendResult<String, Object>>> stageSupplier = 
                () -> kafkaTemplate.send(record);

        java.util.function.Supplier<java.util.concurrent.CompletionStage<SendResult<String, Object>>> cbStageSupplier = 
                () -> circuitBreaker.executeCompletionStage(stageSupplier);

        CompletableFuture<SendResult<String, Object>> future = retry.executeCompletionStage(
                scheduledExecutorService,
                cbStageSupplier
        ).toCompletableFuture();

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                failureCounter.increment();
                log.error("Failed to publish event to Kafka directly: ID={}, Type={}, Topic={}", 
                        event.getEventId(), event.getEventType(), topic, ex);
            } else {
                successCounter.increment();
                log.debug("Published event directly to Kafka: ID={}, Type={}, Topic={}, Partition={}, Offset={}",
                        event.getEventId(), event.getEventType(), topic,
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });

        return future;
    }

    @Override
    public void sendToDlq(BaseEvent event, String originalTopic, int retryCount, Throwable exception) {
        String key = determinePartitionKey(event);
        String aggregateId = key;
        String aggregateType = determineAggregateType(event);
        String topic = "outbox.dlq";

        ProducerRecord<String, Object> record = new ProducerRecord<>(topic, key, event);

        record.headers().add("eventId", event.getEventId().getBytes(StandardCharsets.UTF_8));
        if (aggregateId != null) {
            record.headers().add("aggregateId", aggregateId.getBytes(StandardCharsets.UTF_8));
        }
        if (aggregateType != null) {
            record.headers().add("aggregateType", aggregateType.getBytes(StandardCharsets.UTF_8));
        }
        if (event.getTraceId() != null) {
            record.headers().add("traceId", event.getTraceId().getBytes(StandardCharsets.UTF_8));
        }
        if (event.getCorrelationId() != null) {
            record.headers().add("correlationId", event.getCorrelationId().getBytes(StandardCharsets.UTF_8));
        }

        if (originalTopic != null) {
            record.headers().add("originalTopic", originalTopic.getBytes(StandardCharsets.UTF_8));
        }
        record.headers().add("retryCount", String.valueOf(retryCount).getBytes(StandardCharsets.UTF_8));
        if (exception != null) {
            record.headers().add("exceptionClass", exception.getClass().getName().getBytes(StandardCharsets.UTF_8));
            String msg = exception.getMessage() != null ? exception.getMessage() : "Unknown error";
            record.headers().add("exceptionMessage", msg.getBytes(StandardCharsets.UTF_8));
        }
        record.headers().add("timestamp", String.valueOf(System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8));

        CompletableFuture<SendResult<String, Object>> future = kafkaTemplate.send(record);
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to send event to DLQ: ID={}, Error={}", event.getEventId(), ex.getMessage());
            } else {
                log.info("Sent event to DLQ successfully: ID={}, Topic={}", event.getEventId(), topic);
            }
        });
    }

    private String determineTopic(String eventType) {
        if (eventType == null) return "outbox.dlq";
        if (eventType.equals("user.created")) return "user.created";
        if (eventType.equals("user.verified")) return "user.verified";
        if (eventType.equals("user.updated")) return "user.updated";
        if (eventType.equals("user.deleted")) return "user.deleted";
        if (eventType.equals("user.preference.updated")) return "user.preference.updated";
        if (eventType.equals("user.kyc.updated")) return "user.kyc.updated";
        if (eventType.startsWith("user.")) return "user-events";
        if (eventType.startsWith("notification.")) return "notification.events";
        if (eventType.startsWith("audit.")) return "audit-events";
        return "outbox.dlq";
    }

    private String determinePartitionKey(BaseEvent event) {
        if (event.getUserId() != null) {
            return event.getUserId().toString();
        }
        return event.getEventId();
    }

    private String determineAggregateType(BaseEvent event) {
        if (event.getEventType() != null && event.getEventType().contains(".")) {
            return event.getEventType().split("\\.")[0];
        }
        return event.getClass().getSimpleName().replace("Event", "");
    }
}
