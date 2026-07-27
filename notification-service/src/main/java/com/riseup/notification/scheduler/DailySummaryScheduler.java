package com.riseup.notification.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DailySummaryScheduler {

    private static final Logger log = LoggerFactory.getLogger(DailySummaryScheduler.class);

    @Scheduled(cron = "0 0 20 * * ?")
    @SchedulerLock(name = "DailySummaryScheduler_sendDigest", lockAtLeastFor = "10s", lockAtMostFor = "5m")
    public void sendDigest() {
        log.info("Executing ShedLock DailySummaryScheduler: generating daily account & portfolio digest alerts");
    }
}
