package com.riseup.monitoring.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DashboardSnapshotScheduler {

    private static final Logger log = LoggerFactory.getLogger(DashboardSnapshotScheduler.class);

    @Scheduled(fixedDelay = 300000)
    @SchedulerLock(name = "DashboardSnapshotScheduler_snapshot", lockAtLeastFor = "10s", lockAtMostFor = "4m")
    public void snapshotDashboards() {
        log.info("Executing ShedLock DashboardSnapshotScheduler: pre-rendering dashboard snapshots into Redis");
    }
}
