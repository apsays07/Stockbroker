package com.riseup.backend.monitoring.dto;

import java.util.Map;

public class HealthResponse {
    private String status;
    private Map<String, Object> database;
    private Map<String, Object> redis;
    private Map<String, Object> kafka;
    private Map<String, Object> smtp;
    private Map<String, Object> disk;
    private Map<String, Object> externalApi;

    public HealthResponse() {}

    public HealthResponse(String status, Map<String, Object> database, Map<String, Object> redis, Map<String, Object> kafka, Map<String, Object> smtp, Map<String, Object> disk, Map<String, Object> externalApi) {
        this.status = status;
        this.database = database;
        this.redis = redis;
        this.kafka = kafka;
        this.smtp = smtp;
        this.disk = disk;
        this.externalApi = externalApi;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Map<String, Object> getDatabase() { return database; }
    public void setDatabase(Map<String, Object> database) { this.database = database; }

    public Map<String, Object> getRedis() { return redis; }
    public void setRedis(Map<String, Object> redis) { this.redis = redis; }

    public Map<String, Object> getKafka() { return kafka; }
    public void setKafka(Map<String, Object> kafka) { this.kafka = kafka; }

    public Map<String, Object> getSmtp() { return smtp; }
    public void setSmtp(Map<String, Object> smtp) { this.smtp = smtp; }

    public Map<String, Object> getDisk() { return disk; }
    public void setDisk(Map<String, Object> disk) { this.disk = disk; }

    public Map<String, Object> getExternalApi() { return externalApi; }
    public void setExternalApi(Map<String, Object> externalApi) { this.externalApi = externalApi; }
}
