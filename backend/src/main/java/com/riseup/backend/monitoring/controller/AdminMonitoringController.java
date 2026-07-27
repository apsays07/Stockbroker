package com.riseup.backend.monitoring.controller;

import com.riseup.backend.monitoring.alert.SlowRequestInterceptor;
import com.riseup.backend.monitoring.dto.*;
import com.riseup.backend.monitoring.health.*;
import com.riseup.backend.monitoring.metrics.RequestMetricsFilter;
import com.riseup.backend.monitoring.metrics.WebSocketMetricsListener;
import com.riseup.backend.monitoring.service.*;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.actuate.health.Health;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/api/admin/system")
@PreAuthorize("hasRole('ADMIN')")
public class AdminMonitoringController {

    private final DatabaseHealthIndicator databaseHealthIndicator;
    private final RedisHealthIndicator redisHealthIndicator;
    private final KafkaHealthIndicator kafkaHealthIndicator;
    private final SMTPHealthIndicator smtpHealthIndicator;
    private final DiskHealthIndicator diskHealthIndicator;
    private final ExternalApiHealthIndicator externalApiHealthIndicator;

    private final JvmMonitoringService jvmMonitoringService;
    private final BusinessMetricsService businessMetricsService;
    private final PerformanceMetricsService performanceMetricsService;
    private final CacheMetricsService cacheMetricsService;
    private final MonitoringAlertService monitoringAlertService;

    private final RequestMetricsFilter requestMetricsFilter;
    private final SlowRequestInterceptor slowRequestInterceptor;
    private final WebSocketMetricsListener webSocketMetricsListener;
    private final MeterRegistry meterRegistry;

    public AdminMonitoringController(
            DatabaseHealthIndicator databaseHealthIndicator,
            RedisHealthIndicator redisHealthIndicator,
            Optional<KafkaHealthIndicator> kafkaHealthIndicator,
            SMTPHealthIndicator smtpHealthIndicator,
            DiskHealthIndicator diskHealthIndicator,
            ExternalApiHealthIndicator externalApiHealthIndicator,
            JvmMonitoringService jvmMonitoringService,
            BusinessMetricsService businessMetricsService,
            PerformanceMetricsService performanceMetricsService,
            CacheMetricsService cacheMetricsService,
            MonitoringAlertService monitoringAlertService,
            RequestMetricsFilter requestMetricsFilter,
            SlowRequestInterceptor slowRequestInterceptor,
            WebSocketMetricsListener webSocketMetricsListener,
            MeterRegistry meterRegistry) {
        this.databaseHealthIndicator = databaseHealthIndicator;
        this.redisHealthIndicator = redisHealthIndicator;
        this.kafkaHealthIndicator = kafkaHealthIndicator.orElse(null);
        this.smtpHealthIndicator = smtpHealthIndicator;
        this.diskHealthIndicator = diskHealthIndicator;
        this.externalApiHealthIndicator = externalApiHealthIndicator;
        this.jvmMonitoringService = jvmMonitoringService;
        this.businessMetricsService = businessMetricsService;
        this.performanceMetricsService = performanceMetricsService;
        this.cacheMetricsService = cacheMetricsService;
        this.monitoringAlertService = monitoringAlertService;
        this.requestMetricsFilter = requestMetricsFilter;
        this.slowRequestInterceptor = slowRequestInterceptor;
        this.webSocketMetricsListener = webSocketMetricsListener;
        this.meterRegistry = meterRegistry;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponse> getHealth() {
        Health db = databaseHealthIndicator.health();
        Health redis = redisHealthIndicator.health();
        Health kafka = kafkaHealthIndicator != null ? kafkaHealthIndicator.health() : Health.up().withDetail("status", "Kafka is disabled by configuration").build();
        Health smtp = smtpHealthIndicator.health();
        Health disk = diskHealthIndicator.health();
        Health ext = externalApiHealthIndicator.health();

        String overallStatus = "UP";
        if (db.getStatus() == org.springframework.boot.actuate.health.Status.DOWN || 
            redis.getStatus() == org.springframework.boot.actuate.health.Status.DOWN) {
            overallStatus = "DOWN";
        }

        return ResponseEntity.ok(new HealthResponse(overallStatus, db.getDetails(), redis.getDetails(), kafka.getDetails(), smtp.getDetails(), disk.getDetails(), ext.getDetails()));
    }

    @GetMapping("/jvm")
    public ResponseEntity<JvmMetricsResponse> getJvm() {
        return ResponseEntity.ok(new JvmMetricsResponse(
                jvmMonitoringService.getMemoryMetrics(),
                jvmMonitoringService.getThreadMetrics(),
                jvmMonitoringService.getGcMetrics(),
                jvmMonitoringService.getCpuMetrics(),
                jvmMonitoringService.getFileDescriptorMetrics()
        ));
    }

    @GetMapping("/jvm/gc")
    public ResponseEntity<Map<String, Object>> getJvmGc() {
        return ResponseEntity.ok(jvmMonitoringService.getGcMetrics());
    }

    @GetMapping("/http")
    public ResponseEntity<Map<String, Object>> getHttp() {
        Map<String, Object> map = new HashMap<>();
        map.put("topSlowApis", slowRequestInterceptor.getSlowRequests());
        map.put("top4xxEndpoints", requestMetricsFilter.getTop4xxEndpoints());
        map.put("top5xxEndpoints", requestMetricsFilter.getTop5xxEndpoints());
        map.put("averageLatencies", requestMetricsFilter.getAverageLatencies());
        return ResponseEntity.ok(map);
    }

    @GetMapping("/threads")
    public ResponseEntity<Map<String, Object>> getThreads() {
        Map<String, Object> map = new HashMap<>();
        map.put("jvmThreads", jvmMonitoringService.getThreadMetrics());
        
        Map<String, Object> executors = new HashMap<>();
        try {
            executors.put("activeThreads", meterRegistry.find("executor.active").gauge().value());
            executors.put("queueSize", meterRegistry.find("executor.queued").gauge().value());
            executors.put("completedTasks", meterRegistry.find("executor.completed").functionCounter().count());
        } catch (Exception ignored) {}
        map.put("executors", executors);
        
        return ResponseEntity.ok(map);
    }

    @GetMapping("/database")
    public ResponseEntity<DatabaseMetricsResponse> getDatabase() {
        Health db = databaseHealthIndicator.health();
        Map<String, Object> latency = Map.of("queryLatencyMs", db.getDetails().getOrDefault("queryLatencyMs", 0L));
        return ResponseEntity.ok(new DatabaseMetricsResponse(db.getStatus().toString(), db.getDetails(), latency));
    }

    @GetMapping("/redis")
    public ResponseEntity<RedisMetricsResponse> getRedis() {
        Health redis = redisHealthIndicator.health();
        Map<String, Object> cacheStats = cacheMetricsService.getCacheStatistics();
        Map<String, Object> stats = new HashMap<>(redis.getDetails());
        stats.putAll(cacheStats);
        return ResponseEntity.ok(new RedisMetricsResponse(redis.getStatus().toString(), stats));
    }

    @GetMapping("/kafka")
    public ResponseEntity<KafkaMetricsResponse> getKafka() {
        Health kafka = kafkaHealthIndicator != null ? kafkaHealthIndicator.health() : Health.up().build();
        Map<String, Object> throughput = Map.of(
                "eventsPublishedTotal", businessMetricsService.getTodayOrdersCount(),
                "eventsConsumedTotal", businessMetricsService.getTodayTradesCount()
        );
        return ResponseEntity.ok(new KafkaMetricsResponse(kafka.getStatus().toString(), kafka.getDetails(), Map.of(), throughput));
    }

    @GetMapping("/cache")
    public ResponseEntity<Map<String, Object>> getCache() {
        return ResponseEntity.ok(cacheMetricsService.getCacheStatistics());
    }

    @GetMapping("/business")
    public ResponseEntity<BusinessMetricsResponse> getBusiness() {
        Map<String, Object> authentication = Map.of(
                "activeTraders", businessMetricsService.getActiveTradersCount()
        );
        Map<String, Object> trading = Map.of(
                "todayOrders", businessMetricsService.getTodayOrdersCount(),
                "todayTrades", businessMetricsService.getTodayTradesCount()
        );
        Map<String, Object> wallet = Map.of(
                "todayRevenue", businessMetricsService.getTodayRevenue(),
                "todayBrokerage", businessMetricsService.getTodayBrokerage()
        );

        return ResponseEntity.ok(new BusinessMetricsResponse(authentication, trading, wallet, Map.of(), Map.of(), Map.of(), Map.of()));
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<AlertResponse>> getAlerts() {
        return ResponseEntity.ok(monitoringAlertService.getAlerts());
    }

    @PostMapping("/alerts/{alertId}/acknowledge")
    public ResponseEntity<Map<String, Object>> acknowledgeAlert(@PathVariable String alertId, Principal principal) {
        boolean acknowledged = monitoringAlertService.acknowledgeAlert(alertId, principal.getName());
        return ResponseEntity.ok(Map.of("acknowledged", acknowledged));
    }

    @PostMapping("/alerts/webhook")
    @PreAuthorize("permitAll()") 
    public ResponseEntity<Map<String, Object>> handleAlertmanagerWebhook(@RequestBody Map<String, Object> payload) {
        if (payload != null && payload.containsKey("alerts")) {
            List<Map<String, Object>> alerts = (List<Map<String, Object>>) payload.get("alerts");
            for (Map<String, Object> item : alerts) {
                Map<String, Object> labels = (Map<String, Object>) item.get("labels");
                Map<String, Object> annotations = (Map<String, Object>) item.get("annotations");
                String alertname = labels != null ? (String) labels.get("alertname") : "GenericAlert";
                String description = annotations != null ? (String) annotations.get("description") : "No description provided.";
                String severity = labels != null ? (String) labels.get("severity") : "warning";
                
                monitoringAlertService.addAlertFromAlertmanager(alertname, description, severity);
            }
        }
        return ResponseEntity.ok(Map.of("status", "processed"));
    }

    @GetMapping("/overview")
    public ResponseEntity<SystemOverviewResponse> getOverview() {
        HealthResponse health = getHealth().getBody();
        Map<String, Object> memory = jvmMonitoringService.getMemoryMetrics();
        double cpu = (double) jvmMonitoringService.getCpuMetrics().getOrDefault("processCpuLoad", 0.0);
        RedisMetricsResponse redis = getRedis().getBody();
        KafkaMetricsResponse kafka = getKafka().getBody();
        DatabaseMetricsResponse db = getDatabase().getBody();
        Map<String, Object> cache = cacheMetricsService.getCacheStatistics();
        BusinessMetricsResponse business = getBusiness().getBody();
        List<AlertResponse> alerts = monitoringAlertService.getAlerts();

        return ResponseEntity.ok(new SystemOverviewResponse(
                health,
                cpu,
                memory,
                redis,
                kafka,
                db,
                cache,
                business,
                alerts,
                slowRequestInterceptor.getSlowRequests(),
                requestMetricsFilter.getTop5xxEndpoints()
        ));
    }
}
