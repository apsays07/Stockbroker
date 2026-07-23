package com.riseup.monitoring.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RetentionArchivalScheduler {

    private static final Logger log = LoggerFactory.getLogger(RetentionArchivalScheduler.class);

    @Scheduled(cron = "0 30 2 * * ?")
    @SchedulerLock(name = "RetentionArchivalScheduler_archive", lockAtLeastFor = "30s", lockAtMostFor = "10m")
    public void archiveOldMetrics() {
        log.info("Executing ShedLock RetentionArchivalScheduler: archiving historical monitoring metrics older than retention limit");
    }
}
