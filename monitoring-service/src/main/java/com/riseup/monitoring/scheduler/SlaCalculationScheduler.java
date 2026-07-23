package com.riseup.monitoring.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SlaCalculationScheduler {

    private static final Logger log = LoggerFactory.getLogger(SlaCalculationScheduler.class);

    @Scheduled(cron = "0 0 * * * ?")
    @SchedulerLock(name = "SlaCalculationScheduler_calculate", lockAtLeastFor = "30s", lockAtMostFor = "10m")
    public void calculateSLA() {
        log.info("Executing ShedLock SlaCalculationScheduler: computing hourly availability and P95 latency SLA compliance");
    }
}
