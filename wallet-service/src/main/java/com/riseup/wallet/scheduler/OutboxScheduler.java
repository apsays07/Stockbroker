package com.riseup.wallet.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.riseup.backend.kafka.event.BaseEvent;
import com.riseup.wallet.entity.OutboxEvent;
import com.riseup.wallet.entity.OutboxStatus;
import com.riseup.wallet.repository.OutboxRepository;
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
        this.outboxPublishedCounter = meterRegistry.counter("outbox_published_total");
        this.outboxFailedCounter = meterRegistry.counter("outbox_failed_total");
    }

    @Scheduled(fixedDelayString = "${app.outbox.publisher-interval-ms:5000}")
    @SchedulerLock(name = "OutboxScheduler_processPendingEvents", lockAtMostFor = "4m", lockAtLeastFor = "2s")
    public void processPendingEvents() {
        log.debug("OutboxScheduler: scanning for pending events...");
        processBatch();
    }

    @Transactional
    public void processBatch() {
        List<OutboxEvent> pending = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);

        if (pending.isEmpty()) {
            return;
        }

        log.info("Processing wallet outbox batch: size={}", pending.size());
        for (OutboxEvent event : pending) {
            try {
                // Deserialize event payload
                Class<?> clazz = determineEventClass(event.getEventType());
                BaseEvent baseEvent = (BaseEvent) objectMapper.readValue(event.getPayload(), clazz);

                String topic = determineTopic(event.getEventType());

                // Publish synchronously to verify delivery
                kafkaTemplate.send(topic, event.getAggregateId(), baseEvent).get(5, TimeUnit.SECONDS);

                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
                outboxPublishedCounter.increment();

            } catch (Exception ex) {
                log.error("Failed to publish wallet outbox event id={}", event.getId(), ex);
                event.setStatus(OutboxStatus.FAILED);
                outboxFailedCounter.increment();
            }
            outboxRepository.save(event);
        }
    }

    private String determineTopic(String eventType) {
        if (eventType == null) return "wallet.events";
        if (eventType.startsWith("wallet.")) {
            return "wallet.events";
        }
        return "wallet.events";
    }

    private Class<?> determineEventClass(String eventType) throws ClassNotFoundException {
        if (eventType == null) return BaseEvent.class;
        switch (eventType) {
            case "wallet.funds.reserved": return com.riseup.backend.kafka.event.FundsReservedEvent.class;
            case "wallet.funds.released": return com.riseup.backend.kafka.event.FundsReleasedEvent.class;
            case "wallet.funds.credited": return com.riseup.backend.kafka.event.FundsCreditedEvent.class;
            case "wallet.funds.debited": return com.riseup.backend.kafka.event.FundsDebitedEvent.class;
            case "wallet.updated": return com.riseup.backend.kafka.event.WalletUpdatedEvent.class;
            case "wallet.reservation.confirmed": return com.riseup.backend.kafka.event.ReservationConfirmedEvent.class;
            case "wallet.reservation.cancelled": return com.riseup.backend.kafka.event.ReservationCancelledEvent.class;
            case "wallet.reserved": return com.riseup.backend.kafka.event.WalletReservedEvent.class;
            case "wallet.released": return com.riseup.backend.kafka.event.WalletReleasedEvent.class;
            case "wallet.reservation.failed": return com.riseup.backend.kafka.event.WalletReservationFailedEvent.class;
            default: return BaseEvent.class;
        }
    }
}
