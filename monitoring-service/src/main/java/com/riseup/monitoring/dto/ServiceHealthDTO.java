package com.riseup.monitoring.dto;

import com.riseup.monitoring.entity.enums.HealthStatus;

import java.time.Instant;

public class ServiceHealthDTO {
    private String serviceName;
    private HealthStatus status;
    private Integer healthScore;
    private String detailsJson;
    private Instant lastCheckAt;

    public ServiceHealthDTO() {}

    public ServiceHealthDTO(String serviceName, HealthStatus status, Integer healthScore, String detailsJson, Instant lastCheckAt) {
        this.serviceName = serviceName;
        this.status = status;
        this.healthScore = healthScore;
        this.detailsJson = detailsJson;
        this.lastCheckAt = lastCheckAt;
    }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public HealthStatus getStatus() { return status; }
    public void setStatus(HealthStatus status) { this.status = status; }
    public Integer getHealthScore() { return healthScore; }
    public void setHealthScore(Integer healthScore) { this.healthScore = healthScore; }
    public String getDetailsJson() { return detailsJson; }
    public void setDetailsJson(String detailsJson) { this.detailsJson = detailsJson; }
    public Instant getLastCheckAt() { return lastCheckAt; }
    public void setLastCheckAt(Instant lastCheckAt) { this.lastCheckAt = lastCheckAt; }
}
