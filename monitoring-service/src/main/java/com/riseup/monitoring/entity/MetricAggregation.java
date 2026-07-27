package com.riseup.monitoring.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "metric_aggregation")
public class MetricAggregation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    @Column(name = "metric_key", nullable = false, length = 100)
    private String metricKey;

    @Column(name = "time_granularity", nullable = false, length = 20)
    private String timeGranularity;

    @Column(name = "avg_value", nullable = false)
    private Double avgValue;

    @Column(name = "max_value", nullable = false)
    private Double maxValue;

    @Column(name = "min_value", nullable = false)
    private Double minValue;

    @Column(name = "sample_count", nullable = false)
    private Long sampleCount;

    @Column(name = "bucket_start", nullable = false)
    private Instant bucketStart;

    public MetricAggregation() {}

    public MetricAggregation(Long id, String tenantId, String serviceName, String metricKey, String timeGranularity,
                             Double avgValue, Double maxValue, Double minValue, Long sampleCount, Instant bucketStart) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.serviceName = serviceName;
        this.metricKey = metricKey;
        this.timeGranularity = timeGranularity;
        this.avgValue = avgValue;
        this.maxValue = maxValue;
        this.minValue = minValue;
        this.sampleCount = sampleCount;
        this.bucketStart = bucketStart;
    }

    public static MetricAggregationBuilder builder() {
        return new MetricAggregationBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public String getMetricKey() { return metricKey; }
    public void setMetricKey(String metricKey) { this.metricKey = metricKey; }
    public String getTimeGranularity() { return timeGranularity; }
    public void setTimeGranularity(String timeGranularity) { this.timeGranularity = timeGranularity; }
    public Double getAvgValue() { return avgValue; }
    public void setAvgValue(Double avgValue) { this.avgValue = avgValue; }
    public Double getMaxValue() { return maxValue; }
    public void setMaxValue(Double maxValue) { this.maxValue = maxValue; }
    public Double getMinValue() { return minValue; }
    public void setMinValue(Double minValue) { this.minValue = minValue; }
    public Long getSampleCount() { return sampleCount; }
    public void setSampleCount(Long sampleCount) { this.sampleCount = sampleCount; }
    public Instant getBucketStart() { return bucketStart; }
    public void setBucketStart(Instant bucketStart) { this.bucketStart = bucketStart; }

    public static class MetricAggregationBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String serviceName;
        private String metricKey;
        private String timeGranularity;
        private Double avgValue;
        private Double maxValue;
        private Double minValue;
        private Long sampleCount;
        private Instant bucketStart;

        MetricAggregationBuilder() {}

        public MetricAggregationBuilder id(Long id) { this.id = id; return this; }
        public MetricAggregationBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public MetricAggregationBuilder serviceName(String serviceName) { this.serviceName = serviceName; return this; }
        public MetricAggregationBuilder metricKey(String metricKey) { this.metricKey = metricKey; return this; }
        public MetricAggregationBuilder timeGranularity(String timeGranularity) { this.timeGranularity = timeGranularity; return this; }
        public MetricAggregationBuilder avgValue(Double avgValue) { this.avgValue = avgValue; return this; }
        public MetricAggregationBuilder maxValue(Double maxValue) { this.maxValue = maxValue; return this; }
        public MetricAggregationBuilder minValue(Double minValue) { this.minValue = minValue; return this; }
        public MetricAggregationBuilder sampleCount(Long sampleCount) { this.sampleCount = sampleCount; return this; }
        public MetricAggregationBuilder bucketStart(Instant bucketStart) { this.bucketStart = bucketStart; return this; }

        public MetricAggregation build() {
            return new MetricAggregation(id, tenantId, serviceName, metricKey, timeGranularity, avgValue, maxValue, minValue, sampleCount, bucketStart);
        }
    }
}
