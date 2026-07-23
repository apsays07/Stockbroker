package com.riseup.monitoring.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class SlaRecordDTO {
    private String serviceName;
    private Instant periodStart;
    private Instant periodEnd;
    private BigDecimal availabilityPct;
    private Double p95LatencyMs;
    private Double p99LatencyMs;
    private BigDecimal errorRatePct;
    private Boolean slaMet;

    public SlaRecordDTO() {}

    public SlaRecordDTO(String serviceName, Instant periodStart, Instant periodEnd, BigDecimal availabilityPct,
                        Double p95LatencyMs, Double p99LatencyMs, BigDecimal errorRatePct, Boolean slaMet) {
        this.serviceName = serviceName;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.availabilityPct = availabilityPct;
        this.p95LatencyMs = p95LatencyMs;
        this.p99LatencyMs = p99LatencyMs;
        this.errorRatePct = errorRatePct;
        this.slaMet = slaMet;
    }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public Instant getPeriodStart() { return periodStart; }
    public void setPeriodStart(Instant periodStart) { this.periodStart = periodStart; }
    public Instant getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(Instant periodEnd) { this.periodEnd = periodEnd; }
    public BigDecimal getAvailabilityPct() { return availabilityPct; }
    public void setAvailabilityPct(BigDecimal availabilityPct) { this.availabilityPct = availabilityPct; }
    public Double getP95LatencyMs() { return p95LatencyMs; }
    public void setP95LatencyMs(Double p95LatencyMs) { this.p95LatencyMs = p95LatencyMs; }
    public Double getP99LatencyMs() { return p99LatencyMs; }
    public void setP99LatencyMs(Double p99LatencyMs) { this.p99LatencyMs = p99LatencyMs; }
    public BigDecimal getErrorRatePct() { return errorRatePct; }
    public void setErrorRatePct(BigDecimal errorRatePct) { this.errorRatePct = errorRatePct; }
    public Boolean getSlaMet() { return slaMet; }
    public void setSlaMet(Boolean slaMet) { this.slaMet = slaMet; }
}
