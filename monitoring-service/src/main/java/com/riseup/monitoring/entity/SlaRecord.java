package com.riseup.monitoring.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "sla_records")
public class SlaRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    @Column(name = "period_start", nullable = false)
    private Instant periodStart;

    @Column(name = "period_end", nullable = false)
    private Instant periodEnd;

    @Column(name = "availability_pct", nullable = false, precision = 6, scale = 3)
    private BigDecimal availabilityPct;

    @Column(name = "p95_latency_ms", nullable = false)
    private Double p95LatencyMs;

    @Column(name = "p99_latency_ms", nullable = false)
    private Double p99LatencyMs;

    @Column(name = "error_rate_pct", nullable = false, precision = 6, scale = 3)
    private BigDecimal errorRatePct;

    @Column(name = "sla_met", nullable = false)
    private Boolean slaMet = true;

    public SlaRecord() {}

    public SlaRecord(Long id, String tenantId, String serviceName, Instant periodStart, Instant periodEnd,
                     BigDecimal availabilityPct, Double p95LatencyMs, Double p99LatencyMs,
                     BigDecimal errorRatePct, Boolean slaMet) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.serviceName = serviceName;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
        this.availabilityPct = availabilityPct;
        this.p95LatencyMs = p95LatencyMs;
        this.p99LatencyMs = p99LatencyMs;
        this.errorRatePct = errorRatePct;
        this.slaMet = slaMet != null ? slaMet : true;
    }

    public static SlaRecordBuilder builder() {
        return new SlaRecordBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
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

    public static class SlaRecordBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String serviceName;
        private Instant periodStart;
        private Instant periodEnd;
        private BigDecimal availabilityPct;
        private Double p95LatencyMs;
        private Double p99LatencyMs;
        private BigDecimal errorRatePct;
        private Boolean slaMet = true;

        SlaRecordBuilder() {}

        public SlaRecordBuilder id(Long id) { this.id = id; return this; }
        public SlaRecordBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public SlaRecordBuilder serviceName(String serviceName) { this.serviceName = serviceName; return this; }
        public SlaRecordBuilder periodStart(Instant periodStart) { this.periodStart = periodStart; return this; }
        public SlaRecordBuilder periodEnd(Instant periodEnd) { this.periodEnd = periodEnd; return this; }
        public SlaRecordBuilder availabilityPct(BigDecimal availabilityPct) { this.availabilityPct = availabilityPct; return this; }
        public SlaRecordBuilder p95LatencyMs(Double p95LatencyMs) { this.p95LatencyMs = p95LatencyMs; return this; }
        public SlaRecordBuilder p99LatencyMs(Double p99LatencyMs) { this.p99LatencyMs = p99LatencyMs; return this; }
        public SlaRecordBuilder errorRatePct(BigDecimal errorRatePct) { this.errorRatePct = errorRatePct; return this; }
        public SlaRecordBuilder slaMet(Boolean slaMet) { this.slaMet = slaMet; return this; }

        public SlaRecord build() {
            return new SlaRecord(id, tenantId, serviceName, periodStart, periodEnd, availabilityPct, p95LatencyMs, p99LatencyMs, errorRatePct, slaMet);
        }
    }
}
