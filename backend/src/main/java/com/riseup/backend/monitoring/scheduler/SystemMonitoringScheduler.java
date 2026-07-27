package com.riseup.backend.monitoring.scheduler;

import com.riseup.backend.monitoring.service.JvmMonitoringService;
import com.riseup.backend.monitoring.service.CacheMetricsService;
import com.riseup.backend.monitoring.service.BusinessMetricsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SystemMonitoringScheduler {

    private static final Logger log = LoggerFactory.getLogger(SystemMonitoringScheduler.class);

    private final JvmMonitoringService jvmService;
    private final CacheMetricsService cacheService;
    private final BusinessMetricsService businessMetricsService;

    public SystemMonitoringScheduler(
            JvmMonitoringService jvmService,
            CacheMetricsService cacheService,
            BusinessMetricsService businessMetricsService) {
        this.jvmService = jvmService;
        this.cacheService = cacheService;
        this.businessMetricsService = businessMetricsService;
    }

    @Scheduled(cron = "0 * * * * *") 
    public void collectAndLogSystemStatus() {
        Map<String, Object> cpu = jvmService.getCpuMetrics();
        Map<String, Object> memory = jvmService.getMemoryMetrics();
        Map<String, Object> threads = jvmService.getThreadMetrics();
        Map<String, Object> cache = cacheService.getCacheStatistics();

        double processCpu = (double) cpu.getOrDefault("processCpuLoad", 0.0) * 100.0;
        long usedHeap = (long) memory.getOrDefault("heapUsedBytes", 0L) / (1024 * 1024);
        long maxHeap = (long) memory.getOrDefault("heapMaxBytes", 1L) / (1024 * 1024);
        int liveThreads = (int) threads.getOrDefault("liveThreadsCount", 0);
        double hitRatio = (double) cache.getOrDefault("cacheHitRatioPercent", 0.0);

        log.info("[MONITORING REPORT] CPU Load: {}% | Heap Memory: {}MB/{}MB | Active Threads: {} | Cache Hit Ratio: {}%",
                String.format("%.2f", processCpu), usedHeap, maxHeap, liveThreads, String.format("%.2f", hitRatio));
    }
}
