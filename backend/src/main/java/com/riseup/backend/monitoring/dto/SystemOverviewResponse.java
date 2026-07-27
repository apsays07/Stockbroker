package com.riseup.backend.monitoring.dto;

import java.util.List;
import java.util.Map;

public class SystemOverviewResponse {
    private HealthResponse health;
    private double cpuUsage;
    private Map<String, Object> jvmMemory;
    private RedisMetricsResponse redis;
    private KafkaMetricsResponse kafka;
    private DatabaseMetricsResponse database;
    private Map<String, Object> cache;
    private BusinessMetricsResponse businessKpis;
    private List<AlertResponse> recentAlerts;
    private List<Map<String, Object>> topSlowApis;
    private List<Map<String, Object>> topErrorEndpoints;

    public SystemOverviewResponse() {}

    public SystemOverviewResponse(HealthResponse health, double cpuUsage, Map<String, Object> jvmMemory, RedisMetricsResponse redis, KafkaMetricsResponse kafka, DatabaseMetricsResponse database, Map<String, Object> cache, BusinessMetricsResponse businessKpis, List<AlertResponse> recentAlerts, List<Map<String, Object>> topSlowApis, List<Map<String, Object>> topErrorEndpoints) {
        this.health = health;
        this.cpuUsage = cpuUsage;
        this.jvmMemory = jvmMemory;
        this.redis = redis;
        this.kafka = kafka;
        this.database = database;
        this.cache = cache;
        this.businessKpis = businessKpis;
        this.recentAlerts = recentAlerts;
        this.topSlowApis = topSlowApis;
        this.topErrorEndpoints = topErrorEndpoints;
    }

    public HealthResponse getHealth() { return health; }
    public void setHealth(HealthResponse health) { this.health = health; }

    public double getCpuUsage() { return cpuUsage; }
    public void setCpuUsage(double cpuUsage) { this.cpuUsage = cpuUsage; }

    public Map<String, Object> getJvmMemory() { return jvmMemory; }
    public void setJvmMemory(Map<String, Object> jvmMemory) { this.jvmMemory = jvmMemory; }

    public RedisMetricsResponse getRedis() { return redis; }
    public void setRedis(RedisMetricsResponse redis) { this.redis = redis; }

    public KafkaMetricsResponse getKafka() { return kafka; }
    public void setKafka(KafkaMetricsResponse kafka) { this.kafka = kafka; }

    public DatabaseMetricsResponse getDatabase() { return database; }
    public void setDatabase(DatabaseMetricsResponse database) { this.database = database; }

    public Map<String, Object> getCache() { return cache; }
    public void setCache(Map<String, Object> cache) { this.cache = cache; }

    public BusinessMetricsResponse getBusinessKpis() { return businessKpis; }
    public void setBusinessKpis(BusinessMetricsResponse businessKpis) { this.businessKpis = businessKpis; }

    public List<AlertResponse> getRecentAlerts() { return recentAlerts; }
    public void setRecentAlerts(List<AlertResponse> recentAlerts) { this.recentAlerts = recentAlerts; }

    public List<Map<String, Object>> getTopSlowApis() { return topSlowApis; }
    public void setTopSlowApis(List<Map<String, Object>> topSlowApis) { this.topSlowApis = topSlowApis; }

    public List<Map<String, Object>> getTopErrorEndpoints() { return topErrorEndpoints; }
    public void setTopErrorEndpoints(List<Map<String, Object>> topErrorEndpoints) { this.topErrorEndpoints = topErrorEndpoints; }
}
