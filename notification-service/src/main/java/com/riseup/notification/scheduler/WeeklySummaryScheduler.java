package com.riseup.notification.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class WeeklySummaryScheduler {

    private static final Logger log = LoggerFactory.getLogger(WeeklySummaryScheduler.class);

    @Scheduled(cron = "0 0 8 * * MON")
    @SchedulerLock(name = "WeeklySummaryScheduler_sendDigest", lockAtLeastFor = "10s", lockAtMostFor = "5m")
    public void sendDigest() {
        log.info("Executing ShedLock WeeklySummaryScheduler: generating weekly market activity summary digests");
    }
}
