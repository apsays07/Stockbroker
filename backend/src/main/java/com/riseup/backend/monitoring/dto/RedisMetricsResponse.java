package com.riseup.backend.monitoring.dto;

import java.util.Map;

public class RedisMetricsResponse {
    private String status;
    private Map<String, Object> statistics;

    public RedisMetricsResponse() {}

    public RedisMetricsResponse(String status, Map<String, Object> statistics) {
        this.status = status;
        this.statistics = statistics;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Map<String, Object> getStatistics() { return statistics; }
    public void setStatistics(Map<String, Object> statistics) { this.statistics = statistics; }
}
