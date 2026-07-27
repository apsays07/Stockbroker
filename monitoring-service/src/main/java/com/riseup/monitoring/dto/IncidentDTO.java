package com.riseup.monitoring.dto;

import com.riseup.monitoring.entity.enums.AlertSeverity;
import com.riseup.monitoring.entity.enums.IncidentStatus;

import java.time.Instant;
import java.util.List;

public class IncidentDTO {
    private Long id;
    private String incidentNumber;
    private String title;
    private String serviceName;
    private AlertSeverity severity;
    private IncidentStatus status;
    private String assignedTo;
    private String rootCause;
    private Instant openedAt;
    private Instant closedAt;
    private List<AlertDTO> alerts;

    public IncidentDTO() {}

    public IncidentDTO(Long id, String incidentNumber, String title, String serviceName, AlertSeverity severity,
                       IncidentStatus status, String assignedTo, String rootCause, Instant openedAt, Instant closedAt, List<AlertDTO> alerts) {
        this.id = id;
        this.incidentNumber = incidentNumber;
        this.title = title;
        this.serviceName = serviceName;
        this.severity = severity;
        this.status = status;
        this.assignedTo = assignedTo;
        this.rootCause = rootCause;
        this.openedAt = openedAt;
        this.closedAt = closedAt;
        this.alerts = alerts;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getIncidentNumber() { return incidentNumber; }
    public void setIncidentNumber(String incidentNumber) { this.incidentNumber = incidentNumber; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public AlertSeverity getSeverity() { return severity; }
    public void setSeverity(AlertSeverity severity) { this.severity = severity; }
    public IncidentStatus getStatus() { return status; }
    public void setStatus(IncidentStatus status) { this.status = status; }
    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    public String getRootCause() { return rootCause; }
    public void setRootCause(String rootCause) { this.rootCause = rootCause; }
    public Instant getOpenedAt() { return openedAt; }
    public void setOpenedAt(Instant openedAt) { this.openedAt = openedAt; }
    public Instant getClosedAt() { return closedAt; }
    public void setClosedAt(Instant closedAt) { this.closedAt = closedAt; }
    public List<AlertDTO> getAlerts() { return alerts; }
    public void setAlerts(List<AlertDTO> alerts) { this.alerts = alerts; }
}
