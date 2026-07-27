package com.riseup.order.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.order.entity.OutboxEvent;
import com.riseup.order.entity.OutboxStatus;
import com.riseup.order.repository.OutboxRepository;
import com.riseup.order.publisher.OrderEventPublisher;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@Slf4j
public class OutboxScheduler {

    private final OutboxRepository outboxRepository;
    private final OrderEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    @Value("${app.outbox.batch-size:100}")
    private int batchSize;

    @Value("${app.outbox.max-batches-per-run:10}")
    private int maxBatches;

    private final Counter outboxPublishedCounter;
    private final Counter outboxFailedCounter;

    public OutboxScheduler(
            OutboxRepository outboxRepository,
            OrderEventPublisher eventPublisher,
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry) {
        this.outboxRepository = outboxRepository;
        this.eventPublisher = eventPublisher;
        this.objectMapper = objectMapper;
        this.outboxPublishedCounter = meterRegistry.counter("outbox_published_total");
        this.outboxFailedCounter = meterRegistry.counter("outbox_failed_total");
        
        // Register gauge for pending outbox events size
        meterRegistry.gauge("outbox_pending_events", this, scheduler -> 
                scheduler.outboxRepository.findPendingEvents(
                        OutboxStatus.PENDING, Instant.now(), PageRequest.of(0, 1)
                ).size()
        );
    }

    @Scheduled(fixedDelayString = "${app.outbox.publisher-interval-ms:5000}")
    @SchedulerLock(name = "OutboxScheduler_processPendingEvents", lockAtMostFor = "4m", lockAtLeastFor = "2s")
    public void processPendingEvents() {
        log.debug("OutboxScheduler: scanning for pending events...");
        int batchCount = 0;
        boolean hasMore = true;

        while (hasMore && batchCount < maxBatches) {
            hasMore = processBatch();
            batchCount++;
        }
    }

    @Transactional
    public boolean processBatch() {
        List<OutboxEvent> pending = outboxRepository.findPendingEvents(
                OutboxStatus.PENDING, Instant.now(), PageRequest.of(0, batchSize)
        );

        if (pending.isEmpty()) {
            return false;
        }

        log.info("Processing outbox batch: size={}", pending.size());
        for (OutboxEvent event : pending) {
            try {
                Class<?> clazz = Class.forName(event.getEventClass());
                BaseEvent baseEvent = (BaseEvent) objectMapper.readValue(event.getPayload(), clazz);

                // Determine appropriate Kafka Topic based on event properties or naming
                String topic = determineTopic(event.getEventType());

                // Publish synchronously to ensure order / reliability
                eventPublisher.publish(topic, event.getAggregateId(), baseEvent);

                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
                outboxPublishedCounter.increment();

            } catch (Exception ex) {
                log.error("Failed to publish outbox event id={}", event.getId(), ex);
                int retries = event.getRetryCount() + 1;
                event.setRetryCount(retries);
                event.setLastError(ex.getMessage());

                if (retries >= 3) {
                    event.setStatus(OutboxStatus.FAILED);
                    outboxFailedCounter.increment();
                } else {
                    // Exponential backoff: retry in 5 * 2^retries seconds
                    long delaySec = 5L * (long) Math.pow(2, retries);
                    event.setNextRetryAt(Instant.now().plus(delaySec, ChronoUnit.SECONDS));
                }
            }
            outboxRepository.save(event);
        }
        return pending.size() == batchSize;
    }

    private String determineTopic(String eventType) {
        if (eventType == null) return "orders.events";
        if (eventType.startsWith("order.saga") || eventType.startsWith("wallet.reserved")) {
            return "wallet.events";
        }
        if (eventType.startsWith("order.executed")) {
            return "orders.events";
        }
        if (eventType.startsWith("order.cancelled")) {
            return "orders.events";
        }
        return "orders.events";
    }

    // Daily retention cleanup task (Runs at 1 AM every day)
    @Scheduled(cron = "0 0 1 * * ?")
    @SchedulerLock(name = "OutboxScheduler_cleanupPublishedEvents", lockAtMostFor = "23h", lockAtLeastFor = "1h")
    @Transactional
    public void cleanupPublishedEvents() {
        Instant cutoff = Instant.now().minus(30, ChronoUnit.DAYS);
        log.info("Starting outbox cleanup for events published before {}", cutoff);
        long deleted = outboxRepository.deleteByStatusAndCreatedAtBefore(OutboxStatus.PUBLISHED, cutoff);
        log.info("Deleted {} published outbox events from retention", deleted);
    }
}
