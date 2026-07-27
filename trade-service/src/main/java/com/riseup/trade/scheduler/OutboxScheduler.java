package com.riseup.trade.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.trade.entity.OutboxEvent;
import com.riseup.trade.entity.enums.OutboxStatus;
import com.riseup.trade.repository.OutboxRepository;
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
    private final Counter outboxFailedCounter;

    public OutboxScheduler(
            OutboxRepository outboxRepository,
            KafkaTemplate<String, Object> kafkaTemplate,
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.outboxPublishedCounter = meterRegistry.counter("trade_outbox_published_total");
        this.outboxFailedCounter = meterRegistry.counter("trade_outbox_failed_total");
    }

    @Scheduled(fixedDelayString = "${app.outbox.publisher-interval-ms:5000}")
    @SchedulerLock(name = "TradeOutboxScheduler_processPendingEvents", lockAtMostFor = "4m", lockAtLeastFor = "2s")
    public void processPendingEvents() {
        log.debug("OutboxScheduler: scanning for pending trade events...");
        processBatch();
    }

    @Transactional
    public void processBatch() {
        List<OutboxEvent> pending = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);

        if (pending.isEmpty()) {
            return;
        }

        log.info("Processing trade outbox batch: size={}", pending.size());
        for (OutboxEvent event : pending) {
            try {
                Class<?> clazz = determineEventClass(event.getEventType());
                BaseEvent baseEvent = (BaseEvent) objectMapper.readValue(event.getPayload(), clazz);
                String topic = determineTopic(event.getEventType());

                // Synchronous send to verify Kafka write confirmation
                kafkaTemplate.send(topic, event.getAggregateId(), baseEvent).get(5, TimeUnit.SECONDS);

                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
                outboxPublishedCounter.increment();

            } catch (Exception ex) {
                log.error("Failed to publish trade outbox event id={}", event.getId(), ex);
                event.setStatus(OutboxStatus.FAILED);
                outboxFailedCounter.increment();
            }
            outboxRepository.save(event);
        }
    }

    private String determineTopic(String eventType) {
        if (eventType == null) return "trade.events";
        if (eventType.startsWith("trade.")) return "trade.events";
        return "trade.events";
    }

    private Class<?> determineEventClass(String eventType) {
        if (eventType == null) return BaseEvent.class;
        switch (eventType) {
            case "trade.executed": return com.riseup.backend.kafka.event.TradeExecutedEvent.class;
            case "trade.execution.failed": return com.riseup.backend.kafka.event.TradeExecutionFailedEvent.class;
            default: return BaseEvent.class;
        }
    }
}
