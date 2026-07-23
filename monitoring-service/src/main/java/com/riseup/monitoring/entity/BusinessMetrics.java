package com.riseup.monitoring.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "business_metrics")
public class BusinessMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "metric_category", nullable = false, length = 50)
    private String metricCategory;

    @Column(name = "metric_key", nullable = false, length = 100)
    private String metricKey;

    @Column(name = "numeric_value", nullable = false, precision = 18, scale = 4)
    private BigDecimal numericValue = BigDecimal.ZERO;

    @Column(name = "metadata_json", columnDefinition = "TEXT")
    private String metadataJson;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt = Instant.now();

    public BusinessMetrics() {}

    public BusinessMetrics(Long id, String tenantId, String metricCategory, String metricKey,
                           BigDecimal numericValue, String metadataJson, Instant recordedAt) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.metricCategory = metricCategory;
        this.metricKey = metricKey;
        this.numericValue = numericValue != null ? numericValue : BigDecimal.ZERO;
        this.metadataJson = metadataJson;
        this.recordedAt = recordedAt != null ? recordedAt : Instant.now();
    }

    public static BusinessMetricsBuilder builder() {
        return new BusinessMetricsBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getMetricCategory() { return metricCategory; }
    public void setMetricCategory(String metricCategory) { this.metricCategory = metricCategory; }
    public String getMetricKey() { return metricKey; }
    public void setMetricKey(String metricKey) { this.metricKey = metricKey; }
    public BigDecimal getNumericValue() { return numericValue; }
    public void setNumericValue(BigDecimal numericValue) { this.numericValue = numericValue; }
    public String getMetadataJson() { return metadataJson; }
    public void setMetadataJson(String metadataJson) { this.metadataJson = metadataJson; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }

    public static class BusinessMetricsBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String metricCategory;
        private String metricKey;
        private BigDecimal numericValue = BigDecimal.ZERO;
        private String metadataJson;
        private Instant recordedAt = Instant.now();

        BusinessMetricsBuilder() {}

        public BusinessMetricsBuilder id(Long id) { this.id = id; return this; }
        public BusinessMetricsBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public BusinessMetricsBuilder metricCategory(String metricCategory) { this.metricCategory = metricCategory; return this; }
        public BusinessMetricsBuilder metricKey(String metricKey) { this.metricKey = metricKey; return this; }
        public BusinessMetricsBuilder numericValue(BigDecimal numericValue) { this.numericValue = numericValue; return this; }
        public BusinessMetricsBuilder metadataJson(String metadataJson) { this.metadataJson = metadataJson; return this; }
        public BusinessMetricsBuilder recordedAt(Instant recordedAt) { this.recordedAt = recordedAt; return this; }

        public BusinessMetrics build() {
            return new BusinessMetrics(id, tenantId, metricCategory, metricKey, numericValue, metadataJson, recordedAt);
        }
    }
}
