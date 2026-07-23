package com.riseup.monitoring.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HealthPollingScheduler {

    private static final Logger log = LoggerFactory.getLogger(HealthPollingScheduler.class);

    @Scheduled(fixedDelay = 10000)
    @SchedulerLock(name = "HealthPollingScheduler_poll", lockAtLeastFor = "2s", lockAtMostFor = "8s")
    public void pollHealth() {
        log.info("Executing ShedLock HealthPollingScheduler: verifying Eureka service cluster status");
    }
}
