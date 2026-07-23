package com.riseup.monitoring.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(CleanupScheduler.class);

    @Scheduled(cron = "0 30 1 * * ?")
    @SchedulerLock(name = "CleanupScheduler_purge", lockAtLeastFor = "30s", lockAtMostFor = "10m")
    public void purgeExpiredData() {
        log.info("Executing ShedLock CleanupScheduler: purging expired temporary monitoring data");
    }
}
