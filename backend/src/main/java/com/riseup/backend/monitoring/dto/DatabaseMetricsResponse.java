package com.riseup.backend.monitoring.dto;

import java.util.Map;

public class DatabaseMetricsResponse {
    private String status;
    private Map<String, Object> connectionPool;
    private Map<String, Object> latency;

    public DatabaseMetricsResponse() {}

    public DatabaseMetricsResponse(String status, Map<String, Object> connectionPool, Map<String, Object> latency) {
        this.status = status;
        this.connectionPool = connectionPool;
        this.latency = latency;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Map<String, Object> getConnectionPool() { return connectionPool; }
    public void setConnectionPool(Map<String, Object> connectionPool) { this.connectionPool = connectionPool; }

    public Map<String, Object> getLatency() { return latency; }
    public void setLatency(Map<String, Object> latency) { this.latency = latency; }
}
