package com.riseup.backend.monitoring.dto;

import java.time.Instant;

public class AlertResponse {
    private String id;
    private String title;
    private String description;
    private AlertSeverity severity;
    private Instant timestamp;
    private boolean acknowledged;
    private String acknowledgedBy;
    private Instant acknowledgedAt;

    public AlertResponse() {}

    public AlertResponse(String id, String title, String description, AlertSeverity severity, Instant timestamp) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.severity = severity;
        this.timestamp = timestamp;
        this.acknowledged = false;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public AlertSeverity getSeverity() { return severity; }
    public void setSeverity(AlertSeverity severity) { this.severity = severity; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public boolean isAcknowledged() { return acknowledged; }
    public void setAcknowledged(boolean acknowledged) { this.acknowledged = acknowledged; }

    public String getAcknowledgedBy() { return acknowledgedBy; }
    public void setAcknowledgedBy(String acknowledgedBy) { this.acknowledgedBy = acknowledgedBy; }

    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(Instant acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
}
