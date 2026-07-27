package com.riseup.notification.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MonthlySummaryScheduler {

    private static final Logger log = LoggerFactory.getLogger(MonthlySummaryScheduler.class);

    @Scheduled(cron = "0 0 9 1 * ?")
    @SchedulerLock(name = "MonthlySummaryScheduler_sendDigest", lockAtLeastFor = "10s", lockAtMostFor = "5m")
    public void sendDigest() {
        log.info("Executing ShedLock MonthlySummaryScheduler: generating monthly statement availability notifications");
    }
}
