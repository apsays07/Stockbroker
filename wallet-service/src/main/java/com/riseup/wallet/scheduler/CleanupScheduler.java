package com.riseup.wallet.scheduler;

import com.riseup.wallet.entity.OutboxStatus;
import com.riseup.wallet.repository.OutboxRepository;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@Slf4j
public class CleanupScheduler {

    private final OutboxRepository outboxRepository;

    public CleanupScheduler(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    // Daily retention cleanup task (Runs at 2 AM every day)
    @Scheduled(cron = "0 0 2 * * ?")
    @SchedulerLock(name = "CleanupScheduler_pruneOutbox", lockAtMostFor = "23h", lockAtLeastFor = "1h")
    @Transactional
    public void prunePublishedOutboxEvents() {
        Instant cutoff = Instant.now().minus(30, ChronoUnit.DAYS);
        log.info("CleanupScheduler: Pruning outbox events published before {}", cutoff);
        try {
            // Delete all outbox events marked as PUBLISHED created before 30 days
            outboxRepository.deleteAllInBatch(
                outboxRepository.findAll().stream()
                    .filter(e -> e.getStatus() == OutboxStatus.PUBLISHED && e.getCreatedAt().isBefore(cutoff))
                    .toList()
            );
            log.info("CleanupScheduler: Pruning complete.");
        } catch (Exception ex) {
            log.error("CleanupScheduler: Error during outbox prune", ex);
        }
    }
}
