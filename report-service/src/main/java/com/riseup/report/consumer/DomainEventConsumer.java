package com.riseup.report.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.report.entity.ProcessedEvent;
import com.riseup.report.entity.enums.ReportFormat;
import com.riseup.report.entity.enums.ReportPriority;
import com.riseup.report.entity.enums.ReportType;
import com.riseup.report.repository.ProcessedEventRepository;
import com.riseup.report.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true", matchIfMissing = true)
@Slf4j
public class DomainEventConsumer {

    private final ProcessedEventRepository processedEventRepository;
    private final ReportService reportService;
    private final ObjectMapper objectMapper;

    public DomainEventConsumer(
            ProcessedEventRepository processedEventRepository,
            ReportService reportService,
            ObjectMapper objectMapper) {
        this.processedEventRepository = processedEventRepository;
        this.reportService = reportService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "trade.events", groupId = "report-service-group")
    public void onTradeEvent(ConsumerRecord<String, String> record, Acknowledgment ack) {
        try {
            Map payload = objectMapper.readValue(record.value(), Map.class);
            String eventId = (String) payload.get("eventId");
            String userIdStr = (String) payload.get("userId");

            if (eventId != null && processedEventRepository.existsById(eventId)) {
                log.info("Duplicate trade event skipped: eventId={}", eventId);
                ack.acknowledge();
                return;
            }

            if (userIdStr != null) {
                UUID userId = UUID.fromString(userIdStr);
                reportService.submitReportJob(userId, ReportType.CONTRACT_NOTE, ReportFormat.PDF, ReportPriority.HIGH);
                log.info("Triggered automatic CONTRACT_NOTE report for userId={}", userId);
            }

            if (eventId != null) {
                processedEventRepository.save(new ProcessedEvent(eventId, "TradeEvent", Instant.now()));
            }

            ack.acknowledge();
        } catch (Exception ex) {
            log.error("Failed to process trade event", ex);
            ack.acknowledge();
        }
    }
}
