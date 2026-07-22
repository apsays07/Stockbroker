package com.riseup.backend.monitoring.service;

import com.riseup.backend.monitoring.dto.AlertResponse;
import com.riseup.backend.monitoring.dto.AlertSeverity;
import com.riseup.backend.monitoring.health.*;
import org.springframework.boot.actuate.health.Status;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MonitoringAlertService {

    private final DatabaseHealthIndicator databaseHealthIndicator;
    private final RedisHealthIndicator redisHealthIndicator;
    private final SMTPHealthIndicator smtpHealthIndicator;
    private final DiskHealthIndicator diskHealthIndicator;
    private final JvmMonitoringService jvmMonitoringService;
    private final CacheMetricsService cacheMetricsService;
    private final BusinessMetricsService businessMetricsService;

    private final Map<String, AlertResponse> activeAlerts = new ConcurrentHashMap<>();

    public MonitoringAlertService(
            DatabaseHealthIndicator databaseHealthIndicator,
            RedisHealthIndicator redisHealthIndicator,
            SMTPHealthIndicator smtpHealthIndicator,
            DiskHealthIndicator diskHealthIndicator,
            JvmMonitoringService jvmMonitoringService,
            CacheMetricsService cacheMetricsService,
            BusinessMetricsService businessMetricsService) {
        this.databaseHealthIndicator = databaseHealthIndicator;
        this.redisHealthIndicator = redisHealthIndicator;
        this.smtpHealthIndicator = smtpHealthIndicator;
        this.diskHealthIndicator = diskHealthIndicator;
        this.jvmMonitoringService = jvmMonitoringService;
        this.cacheMetricsService = cacheMetricsService;
        this.businessMetricsService = businessMetricsService;
    }

    public List<AlertResponse> getAlerts() {
        evaluateAlertRules();
        return new ArrayList<>(activeAlerts.values());
    }

    public boolean acknowledgeAlert(String alertId, String username) {
        for (AlertResponse alert : activeAlerts.values()) {
            if (alert.getId().equals(alertId)) {
                alert.setAcknowledged(true);
                alert.setAcknowledgedBy(username);
                alert.setAcknowledgedAt(Instant.now());
                return true;
            }
        }
        return false;
    }

    public void addAlertFromAlertmanager(String alertName, String description, String severity) {
        String id = UUID.randomUUID().toString();
        AlertSeverity alertSeverity = AlertSeverity.WARNING;
        if ("critical".equalsIgnoreCase(severity)) {
            alertSeverity = AlertSeverity.CRITICAL;
        } else if ("info".equalsIgnoreCase(severity)) {
            alertSeverity = AlertSeverity.INFO;
        }
        activeAlerts.put(alertName, new AlertResponse(id, alertName, description, alertSeverity, Instant.now()));
    }

    private void evaluateAlertRules() {
        if (databaseHealthIndicator.health().getStatus() == Status.DOWN) {
            triggerAlert("DB_DOWN", "Database Connection Down", "DatabaseHealthIndicator returned Status DOWN.", AlertSeverity.CRITICAL);
        } else {
            resolveAlert("DB_DOWN");
        }

        if (redisHealthIndicator.health().getStatus() == Status.DOWN) {
            triggerAlert("REDIS_DOWN", "Redis Cache Connection Down", "RedisHealthIndicator returned Status DOWN.", AlertSeverity.CRITICAL);
        } else {
            resolveAlert("REDIS_DOWN");
        }

        if (smtpHealthIndicator.health().getStatus() == Status.DOWN) {
            triggerAlert("SMTP_DOWN", "SMTP Server Unreachable", "SMTP port test socket connection failed.", AlertSeverity.WARNING);
        } else {
            resolveAlert("SMTP_DOWN");
        }

        if (diskHealthIndicator.health().getStatus() == Status.DOWN) {
            triggerAlert("DISK_LOW", "Disk Space critically low", "DiskHealthIndicator reports usable space is below critical threshold.", AlertSeverity.WARNING);
        } else {
            resolveAlert("DISK_LOW");
        }

        Map<String, Object> cpu = jvmMonitoringService.getCpuMetrics();
        double processCpu = (double) cpu.getOrDefault("processCpuLoad", 0.0);
        if (processCpu > 0.90) {
            triggerAlert("HIGH_CPU", "Process CPU Load > 90%", "App CPU load is currently at " + String.format("%.2f", processCpu * 100) + "%.", AlertSeverity.WARNING);
        } else {
            resolveAlert("HIGH_CPU");
        }

        Map<String, Object> memory = jvmMonitoringService.getMemoryMetrics();
        long usedHeap = (long) memory.getOrDefault("heapUsedBytes", 0L);
        long maxHeap = (long) memory.getOrDefault("heapMaxBytes", 1L);
        if (maxHeap > 0 && ((double) usedHeap / maxHeap) > 0.90) {
            triggerAlert("HIGH_MEM", "JVM Heap usage > 90%", "Heap usage is currently above 90% threshold.", AlertSeverity.WARNING);
        } else {
            resolveAlert("HIGH_MEM");
        }

        Map<String, Object> cache = cacheMetricsService.getCacheStatistics();
        double hitRatio = (double) cache.getOrDefault("cacheHitRatioPercent", 100.0);
        double hits = (double) cache.getOrDefault("cacheHits", 0.0);
        double misses = (double) cache.getOrDefault("cacheMisses", 0.0);
        if ((hits + misses) > 10 && hitRatio < 60.0) {
            triggerAlert("LOW_CACHE_HIT", "Cache Hit Ratio < 60%", "Cache hit ratio is currently at " + String.format("%.2f", hitRatio) + "%.", AlertSeverity.WARNING);
        } else {
            resolveAlert("LOW_CACHE_HIT");
        }
    }

    private void triggerAlert(String key, String title, String description, AlertSeverity severity) {
        if (!activeAlerts.containsKey(key)) {
            String id = UUID.randomUUID().toString();
            activeAlerts.put(key, new AlertResponse(id, title, description, severity, Instant.now()));
        }
    }

    private void resolveAlert(String key) {
        activeAlerts.remove(key);
    }
}
