package com.riseup.monitoring.entity;

import com.riseup.monitoring.entity.enums.AlertSeverity;
import com.riseup.monitoring.entity.enums.AlertStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "alert_history")
public class AlertHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "rule_id")
    private Long ruleId;

    @Column(name = "incident_id")
    private Long incidentId;

    @Column(name = "alert_name", nullable = false, length = 150)
    private String alertName;

    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AlertStatus status = AlertStatus.ACTIVE;

    @Column(nullable = false, length = 500)
    private String summary;

    @Column(name = "details_json", columnDefinition = "TEXT")
    private String detailsJson;

    @Column(name = "triggered_at", nullable = false)
    private Instant triggeredAt = Instant.now();

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    public AlertHistory() {}

    public AlertHistory(Long id, String tenantId, Long ruleId, Long incidentId, String alertName, String serviceName,
                        AlertSeverity severity, AlertStatus status, String summary, String detailsJson,
                        Instant triggeredAt, Instant resolvedAt) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.ruleId = ruleId;
        this.incidentId = incidentId;
        this.alertName = alertName;
        this.serviceName = serviceName;
        this.severity = severity;
        this.status = status != null ? status : AlertStatus.ACTIVE;
        this.summary = summary;
        this.detailsJson = detailsJson;
        this.triggeredAt = triggeredAt != null ? triggeredAt : Instant.now();
        this.resolvedAt = resolvedAt;
    }

    public static AlertHistoryBuilder builder() {
        return new AlertHistoryBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public Long getRuleId() { return ruleId; }
    public void setRuleId(Long ruleId) { this.ruleId = ruleId; }
    public Long getIncidentId() { return incidentId; }
    public void setIncidentId(Long incidentId) { this.incidentId = incidentId; }
    public String getAlertName() { return alertName; }
    public void setAlertName(String alertName) { this.alertName = alertName; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public AlertSeverity getSeverity() { return severity; }
    public void setSeverity(AlertSeverity severity) { this.severity = severity; }
    public AlertStatus getStatus() { return status; }
    public void setStatus(AlertStatus status) { this.status = status; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getDetailsJson() { return detailsJson; }
    public void setDetailsJson(String detailsJson) { this.detailsJson = detailsJson; }
    public Instant getTriggeredAt() { return triggeredAt; }
    public void setTriggeredAt(Instant triggeredAt) { this.triggeredAt = triggeredAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }

    public static class AlertHistoryBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private Long ruleId;
        private Long incidentId;
        private String alertName;
        private String serviceName;
        private AlertSeverity severity;
        private AlertStatus status = AlertStatus.ACTIVE;
        private String summary;
        private String detailsJson;
        private Instant triggeredAt = Instant.now();
        private Instant resolvedAt;

        AlertHistoryBuilder() {}

        public AlertHistoryBuilder id(Long id) { this.id = id; return this; }
        public AlertHistoryBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public AlertHistoryBuilder ruleId(Long ruleId) { this.ruleId = ruleId; return this; }
        public AlertHistoryBuilder incidentId(Long incidentId) { this.incidentId = incidentId; return this; }
        public AlertHistoryBuilder alertName(String alertName) { this.alertName = alertName; return this; }
        public AlertHistoryBuilder serviceName(String serviceName) { this.serviceName = serviceName; return this; }
        public AlertHistoryBuilder severity(AlertSeverity severity) { this.severity = severity; return this; }
        public AlertHistoryBuilder status(AlertStatus status) { this.status = status; return this; }
        public AlertHistoryBuilder summary(String summary) { this.summary = summary; return this; }
        public AlertHistoryBuilder detailsJson(String detailsJson) { this.detailsJson = detailsJson; return this; }
        public AlertHistoryBuilder triggeredAt(Instant triggeredAt) { this.triggeredAt = triggeredAt; return this; }
        public AlertHistoryBuilder resolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; return this; }

        public AlertHistory build() {
            return new AlertHistory(id, tenantId, ruleId, incidentId, alertName, serviceName, severity, status, summary, detailsJson, triggeredAt, resolvedAt);
        }
    }
}
