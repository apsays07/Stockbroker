package com.riseup.monitoring.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "trace_summary")
public class TraceSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "trace_id", nullable = false, unique = true, length = 64)
    private String traceId;

    @Column(name = "root_service", nullable = false, length = 100)
    private String rootService;

    @Column(name = "operation_name", nullable = false, length = 200)
    private String operationName;

    @Column(name = "total_duration_ms", nullable = false)
    private Long totalDurationMs;

    @Column(name = "span_count", nullable = false)
    private Integer spanCount;

    @Column(name = "has_error", nullable = false)
    private Boolean hasError = false;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt = Instant.now();

    public TraceSummary() {}

    public TraceSummary(Long id, String tenantId, String traceId, String rootService, String operationName,
                        Long totalDurationMs, Integer spanCount, Boolean hasError, Instant recordedAt) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.traceId = traceId;
        this.rootService = rootService;
        this.operationName = operationName;
        this.totalDurationMs = totalDurationMs;
        this.spanCount = spanCount;
        this.hasError = hasError != null ? hasError : false;
        this.recordedAt = recordedAt != null ? recordedAt : Instant.now();
    }

    public static TraceSummaryBuilder builder() {
        return new TraceSummaryBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getTraceId() { return traceId; }
    public void setTraceId(String traceId) { this.traceId = traceId; }
    public String getRootService() { return rootService; }
    public void setRootService(String rootService) { this.rootService = rootService; }
    public String getOperationName() { return operationName; }
    public void setOperationName(String operationName) { this.operationName = operationName; }
    public Long getTotalDurationMs() { return totalDurationMs; }
    public void setTotalDurationMs(Long totalDurationMs) { this.totalDurationMs = totalDurationMs; }
    public Integer getSpanCount() { return spanCount; }
    public void setSpanCount(Integer spanCount) { this.spanCount = spanCount; }
    public Boolean getHasError() { return hasError; }
    public void setHasError(Boolean hasError) { this.hasError = hasError; }
    public Instant getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Instant recordedAt) { this.recordedAt = recordedAt; }

    public static class TraceSummaryBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String traceId;
        private String rootService;
        private String operationName;
        private Long totalDurationMs;
        private Integer spanCount;
        private Boolean hasError = false;
        private Instant recordedAt = Instant.now();

        TraceSummaryBuilder() {}

        public TraceSummaryBuilder id(Long id) { this.id = id; return this; }
        public TraceSummaryBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public TraceSummaryBuilder traceId(String traceId) { this.traceId = traceId; return this; }
        public TraceSummaryBuilder rootService(String rootService) { this.rootService = rootService; return this; }
        public TraceSummaryBuilder operationName(String operationName) { this.operationName = operationName; return this; }
        public TraceSummaryBuilder totalDurationMs(Long totalDurationMs) { this.totalDurationMs = totalDurationMs; return this; }
        public TraceSummaryBuilder spanCount(Integer spanCount) { this.spanCount = spanCount; return this; }
        public TraceSummaryBuilder hasError(Boolean hasError) { this.hasError = hasError; return this; }
        public TraceSummaryBuilder recordedAt(Instant recordedAt) { this.recordedAt = recordedAt; return this; }

        public TraceSummary build() {
            return new TraceSummary(id, tenantId, traceId, rootService, operationName, totalDurationMs, spanCount, hasError, recordedAt);
        }
    }
}
