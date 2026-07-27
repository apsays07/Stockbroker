package com.riseup.monitoring.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MetricsAggregationScheduler {

    private static final Logger log = LoggerFactory.getLogger(MetricsAggregationScheduler.class);

    @Scheduled(fixedDelay = 60000)
    @SchedulerLock(name = "MetricsAggregationScheduler_aggregate", lockAtLeastFor = "5s", lockAtMostFor = "55s")
    public void aggregateMetrics() {
        log.info("Executing ShedLock MetricsAggregationScheduler: aggregating 1-minute metric buckets");
    }
}
