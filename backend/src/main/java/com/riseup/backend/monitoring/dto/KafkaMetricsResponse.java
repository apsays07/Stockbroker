package com.riseup.backend.monitoring.dto;

import java.util.Map;

public class KafkaMetricsResponse {
    private String status;
    private Map<String, Object> cluster;
    private Map<String, Object> consumerGroups;
    private Map<String, Object> throughput;

    public KafkaMetricsResponse() {}

    public KafkaMetricsResponse(String status, Map<String, Object> cluster, Map<String, Object> consumerGroups, Map<String, Object> throughput) {
        this.status = status;
        this.cluster = cluster;
        this.consumerGroups = consumerGroups;
        this.throughput = throughput;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Map<String, Object> getCluster() { return cluster; }
    public void setCluster(Map<String, Object> cluster) { this.cluster = cluster; }

    public Map<String, Object> getConsumerGroups() { return consumerGroups; }
    public void setConsumerGroups(Map<String, Object> consumerGroups) { this.consumerGroups = consumerGroups; }

    public Map<String, Object> getThroughput() { return throughput; }
    public void setThroughput(Map<String, Object> throughput) { this.throughput = throughput; }
}
