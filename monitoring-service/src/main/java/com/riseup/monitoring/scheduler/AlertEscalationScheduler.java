package com.riseup.monitoring.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AlertEscalationScheduler {

    private static final Logger log = LoggerFactory.getLogger(AlertEscalationScheduler.class);

    @Scheduled(fixedDelay = 30000)
    @SchedulerLock(name = "AlertEscalationScheduler_escalate", lockAtLeastFor = "5s", lockAtMostFor = "25s")
    public void evaluateEscalations() {
        log.info("Executing ShedLock AlertEscalationScheduler: inspecting unacknowledged critical alerts for escalation");
    }
}
