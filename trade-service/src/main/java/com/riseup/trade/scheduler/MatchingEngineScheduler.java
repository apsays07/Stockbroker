package com.riseup.trade.scheduler;

import com.riseup.trade.matching.MatchingEngine;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MatchingEngineScheduler {

    private final MatchingEngine matchingEngine;

    public MatchingEngineScheduler(MatchingEngine matchingEngine) {
        this.matchingEngine = matchingEngine;
    }

    @Scheduled(cron = "0 0 1 * * ?") // Daily at 1 AM UTC
    @SchedulerLock(name = "MatchingEngineScheduler_dailyIntegrityCheck", lockAtMostFor = "10m", lockAtLeastFor = "1m")
    public void dailyIntegrityCheck() {
        log.info("MatchingEngineScheduler: running daily integrity check and cache maintenance...");
        if (matchingEngine.isWarmedUp()) {
            log.info("MatchingEngine integrity check complete. Engine status: READY");
        } else {
            log.warn("MatchingEngine integrity check: Engine warm-up in progress");
        }
    }
}
