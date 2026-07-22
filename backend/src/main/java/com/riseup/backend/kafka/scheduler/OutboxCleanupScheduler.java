package com.riseup.backend.kafka.scheduler;

import com.riseup.backend.kafka.config.OutboxProperties;
import com.riseup.backend.kafka.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class OutboxCleanupScheduler {

    private final OutboxRepository outboxRepository;
    private final OutboxProperties outboxProperties;
    private final io.micrometer.observation.ObservationRegistry observationRegistry;

    @Scheduled(cron = "${app.outbox.cleanup-cron:0 0 2 * * *}")
    @Transactional
    public void cleanupPublishedEvents() {
        io.micrometer.observation.Observation.createNotStarted("job.outbox-cleanup", observationRegistry)
            .observe(() -> {
                try {
                    Instant threshold = Instant.now().minus(outboxProperties.getCleanupDays(), ChronoUnit.DAYS);
                    int deletedCount = outboxRepository.deletePublishedOlderThan(threshold);
                    if (deletedCount > 0) {
                        log.info("Outbox cleanup run: deleted {} published events older than {} days.", deletedCount, outboxProperties.getCleanupDays());
                    }
                } catch (Exception e) {
                    log.error("Error occurred during outbox cleanup scheduler execution", e);
                }
            });
    }
}
