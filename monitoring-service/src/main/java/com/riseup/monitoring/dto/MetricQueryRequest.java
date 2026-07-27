package com.riseup.monitoring.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public class MetricQueryRequest {

    @NotBlank
    private String serviceName;

    @NotBlank
    private String metricKey;

    private Instant startTime;
    private Instant endTime;

    public MetricQueryRequest() {}

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public String getMetricKey() { return metricKey; }
    public void setMetricKey(String metricKey) { this.metricKey = metricKey; }
    public Instant getStartTime() { return startTime; }
    public void setStartTime(Instant startTime) { this.startTime = startTime; }
    public Instant getEndTime() { return endTime; }
    public void setEndTime(Instant endTime) { this.endTime = endTime; }
}
