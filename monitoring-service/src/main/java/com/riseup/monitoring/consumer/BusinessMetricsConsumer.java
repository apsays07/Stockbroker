package com.riseup.monitoring.consumer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.monitoring.entity.BusinessMetrics;
import com.riseup.monitoring.entity.ProcessedEvent;
import com.riseup.monitoring.repository.BusinessMetricsRepository;
import com.riseup.monitoring.repository.ProcessedEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Component
public class BusinessMetricsConsumer {

    private static final Logger log = LoggerFactory.getLogger(BusinessMetricsConsumer.class);

    private final BusinessMetricsRepository metricsRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final ObjectMapper objectMapper;

    public BusinessMetricsConsumer(BusinessMetricsRepository metricsRepository,
                                   ProcessedEventRepository processedEventRepository,
                                   ObjectMapper objectMapper) {
        this.metricsRepository = metricsRepository;
        this.processedEventRepository = processedEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = {"order.events", "trade.events", "wallet.events", "user.events", "report.events", "notification.events"},
                   groupId = "monitoring-service-group")
    @Transactional
    public void consumeDomainEvents(String message) {
        try {
            JsonNode root = objectMapper.readTree(message);
            String eventId = root.has("eventId") ? root.get("eventId").asText() : null;
            String eventType = root.has("eventType") ? root.get("eventType").asText() : "GenericDomainEvent";

            if (eventId != null && processedEventRepository.existsById(eventId)) {
                log.info("Duplicate domain event {} ignored by monitoring consumer", eventId);
                return;
            }

            log.info("Consuming domain event {} for business metrics aggregation", eventType);

            BusinessMetrics metric = BusinessMetrics.builder()
                    .metricCategory("OPERATIONAL_EVENT")
                    .metricKey(eventType)
                    .numericValue(BigDecimal.ONE)
                    .metadataJson(message)
                    .recordedAt(Instant.now())
                    .build();
            metricsRepository.save(metric);

            if (eventId != null) {
                processedEventRepository.save(new ProcessedEvent(eventId, eventType));
            }
        } catch (Exception e) {
            log.error("Failed to parse and aggregate business metric domain event: {}", e.getMessage(), e);
        }
    }
}
