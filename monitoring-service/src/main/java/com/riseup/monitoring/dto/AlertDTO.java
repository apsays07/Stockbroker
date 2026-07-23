package com.riseup.monitoring.dto;

import com.riseup.monitoring.entity.enums.AlertSeverity;
import com.riseup.monitoring.entity.enums.AlertStatus;

import java.time.Instant;

public class AlertDTO {
    private Long id;
    private Long ruleId;
    private Long incidentId;
    private String alertName;
    private String serviceName;
    private AlertSeverity severity;
    private AlertStatus status;
    private String summary;
    private String detailsJson;
    private Instant triggeredAt;
    private Instant resolvedAt;

    public AlertDTO() {}

    public AlertDTO(Long id, Long ruleId, Long incidentId, String alertName, String serviceName,
                    AlertSeverity severity, AlertStatus status, String summary, String detailsJson,
                    Instant triggeredAt, Instant resolvedAt) {
        this.id = id;
        this.ruleId = ruleId;
        this.incidentId = incidentId;
        this.alertName = alertName;
        this.serviceName = serviceName;
        this.severity = severity;
        this.status = status;
        this.summary = summary;
        this.detailsJson = detailsJson;
        this.triggeredAt = triggeredAt;
        this.resolvedAt = resolvedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
}
