package com.riseup.backend.kafka.consumer;

import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.backend.kafka.service.IdempotentConsumerService;
import io.micrometer.core.instrument.MeterRegistry;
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
public class AnalyticsConsumer {

    private final MeterRegistry meterRegistry;
    private final IdempotentConsumerService idempotencyService;

    @KafkaListener(
            topics = {"user-events", "orders.events", "wallet.events"},
            groupId = "riseup-analytics-group",
            concurrency = "${spring.kafka.listener.concurrency:3}"
    )
    public void consume(ConsumerRecord<String, Object> record, Acknowledgment ack) {
        Object value = record.value();
        
        String eventId = (value instanceof BaseEvent) ? ((BaseEvent) value).getEventId() : "N/A";
        String traceId = org.slf4j.MDC.get("traceId");
        String correlationId = org.slf4j.MDC.get("correlationId");
        Marker performanceMarker = MarkerFactory.getMarker("PERFORMANCE");
        log.info(performanceMarker, "Kafka Consumer: Topic={}, Partition={}, Offset={}, Key={}, ConsumerGroup=\"riseup-analytics-group\", EventId={}, CorrelationId={}, TraceId={}",
                record.topic(), record.partition(), record.offset(), record.key(), eventId, correlationId, traceId);


        if (value instanceof BaseEvent event) {
            idempotencyService.setupMdcContext(record, event);
            try {
                if (idempotencyService.checkAndMarkProcessed(event.getEventId())) {
                    ack.acknowledge();
                    return;
                }

                // Increment dynamic metrics based on hierarchical event names
                String metricName = "analytics.events." + event.getEventType();
                meterRegistry.counter(metricName).increment();
                log.info("Successfully updated analytics metrics for: {}", event.getEventId());

            } catch (Exception e) {
                log.error("Failed to process event for analytics: {}", event.getEventId(), e);
                throw e;
            } finally {
                idempotencyService.clearMdcContext();
            }
        } else {
            log.warn("Unknown payload type in analytics consumer: {}", value);
        }

        ack.acknowledge();
    }
}
