package com.riseup.notification.scheduler;

import com.riseup.notification.entity.OutboxEvent;
import com.riseup.notification.entity.enums.OutboxStatus;
import com.riseup.notification.producer.NotificationEventProducer;
import com.riseup.notification.repository.OutboxRepository;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class OutboxScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxScheduler.class);

    private final OutboxRepository outboxRepository;
    private final NotificationEventProducer eventProducer;

    public OutboxScheduler(OutboxRepository outboxRepository, NotificationEventProducer eventProducer) {
        this.outboxRepository = outboxRepository;
        this.eventProducer = eventProducer;
    }

    @Scheduled(fixedDelay = 5000)
    @SchedulerLock(name = "NotificationOutboxScheduler_processPendingEvents", lockAtLeastFor = "2s", lockAtMostFor = "10s")
    @Transactional
    public void processPendingEvents() {
        List<OutboxEvent> pendingEvents = outboxRepository.findTop100ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
        if (pendingEvents.isEmpty()) return;

        log.info("Processing {} pending outbox events", pendingEvents.size());
        for (OutboxEvent event : pendingEvents) {
            try {
                String topic = "notification.events";
                if ("NotificationFailedEvent".equals(event.getEventType())) {
                    topic = "notification.failed.dlt";
                }
                eventProducer.publish(topic, event.getAggregateId(), event.getPayload());
                event.setStatus(OutboxStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
                outboxRepository.save(event);
            } catch (Exception e) {
                log.error("Failed to publish outbox event {}: {}", event.getId(), e.getMessage());
                event.setStatus(OutboxStatus.FAILED);
                outboxRepository.save(event);
            }
        }
    }
}
