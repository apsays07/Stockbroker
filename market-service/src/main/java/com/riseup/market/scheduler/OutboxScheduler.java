package com.riseup.market.scheduler;

import com.riseup.market.outbox.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxScheduler {

    private final OutboxService outboxService;
    private final com.riseup.market.repository.OutboxRepository outboxRepository;
    private final com.riseup.market.repository.ProcessedEventRepository processedEventRepository;

    @Value("${app.outbox.batch-size:100}")
    private int batchSize;

    @Value("${app.outbox.max-batches-per-run:10}")
    private int maxBatches;

    @Scheduled(fixedDelayString = "${app.outbox.publisher-interval-ms:5000}")
    @SchedulerLock(name = "OutboxScheduler_process", lockAtMostFor = "4s", lockAtLeastFor = "1s")
    public void processOutbox() {
        log.debug("Outbox processing triggered via scheduled job");
        try {
            outboxService.publishPendingEvents(batchSize, maxBatches);
        } catch (Exception e) {
            log.error("Outbox scheduler execution encountered an error", e);
        }
    }

    @Scheduled(cron = "0 0 2 * * *")
    @SchedulerLock(name = "OutboxScheduler_cleanup", lockAtMostFor = "10m", lockAtLeastFor = "1m")
    @org.springframework.transaction.annotation.Transactional
    public void cleanupDatabaseEvents() {
        log.info("Starting outbox and processed events retention cleanup...");
        try {
            java.time.Instant outboxThreshold = java.time.Instant.now().minus(java.time.Duration.ofDays(30));
            int deletedOutbox = outboxRepository.deletePublishedOlderThan(outboxThreshold);
            
            java.time.Instant processedThreshold = java.time.Instant.now().minus(java.time.Duration.ofDays(7));
            int deletedProcessed = processedEventRepository.deleteProcessedOlderThan(processedThreshold);
            
            log.info("Cleanup complete. Deleted {} published outbox events, and {} processed event tracking entries", 
                    deletedOutbox, deletedProcessed);
        } catch (Exception e) {
            log.error("Failed to run outbox/processed event cleanup job", e);
        }
    }
}
