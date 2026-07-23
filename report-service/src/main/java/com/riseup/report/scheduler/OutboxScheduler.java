package com.riseup.report.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.report.entity.OutboxEvent;
import com.riseup.report.entity.enums.OutboxStatus;
import com.riseup.report.repository.OutboxRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class OutboxScheduler {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private final Counter outboxPublishedCounter;

    public OutboxScheduler(
            OutboxRepository outboxRepository,
            KafkaTemplate<String, Object> kafkaTemplate,
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.outboxPublishedCounter = meterRegistry.counter("report_outbox_published_total");
    }

    @Scheduled(fixedDelayString = "${app.outbox.publisher-interval-ms:5000}")
    @SchedulerLock(name = "ReportOutboxScheduler_processPendingEvents", lockAtMostFor = "4m", lockAtLeastFor = "2s")
    public void processPendingEvents() {
        processBatch();
    }

    @Transactional
    public void processBatch() {
        List<OutboxEvent> pending = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        if (pending.isEmpty()) return;

        for (OutboxEvent event : pending) {
            try {
                BaseEvent baseEvent = objectMapper.readValue(event.getPayload(), BaseEvent.class);
                kafkaTemplate.send("report.events", event.getAggregateId(), baseEvent).get(5, TimeUnit.SECONDS);

                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
                outboxPublishedCounter.increment();
            } catch (Exception ex) {
                log.error("Failed to publish outbox event id={}", event.getId(), ex);
                event.setStatus(OutboxStatus.FAILED);
            }
            outboxRepository.save(event);
        }
    }
}
