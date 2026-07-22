package com.riseup.backend.kafka.scheduler;

import com.riseup.backend.kafka.config.OutboxProperties;
import com.riseup.backend.kafka.service.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisherScheduler {

    private final OutboxService outboxService;
    private final OutboxProperties outboxProperties;
    private final io.micrometer.observation.ObservationRegistry observationRegistry;

    @Scheduled(fixedDelayString = "${app.outbox.publisher-interval-ms:5000}")
    public void runPublisher() {
        io.micrometer.observation.Observation.createNotStarted("job.outbox-publisher", observationRegistry)
            .observe(() -> {
                try {
                    outboxService.publishPendingEvents(outboxProperties.getBatchSize());
                    outboxService.retryFailedEvents(outboxProperties.getBatchSize());
                } catch (Exception e) {
                    log.error("Error occurred in outbox publisher scheduler", e);
                }
            });
    }
}
