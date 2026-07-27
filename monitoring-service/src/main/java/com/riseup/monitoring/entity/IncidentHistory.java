package com.riseup.monitoring.entity;

import com.riseup.monitoring.entity.enums.AlertSeverity;
import com.riseup.monitoring.entity.enums.IncidentStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "incident_history")
public class IncidentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "incident_number", nullable = false, unique = true, length = 50)
    private String incidentNumber;

    @Column(nullable = false, length = 250)
    private String title;

    @Column(name = "service_name", nullable = false, length = 100)
    private String serviceName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlertSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IncidentStatus status = IncidentStatus.OPEN;

    @Column(name = "assigned_to", length = 100)
    private String assignedTo;

    @Column(name = "root_cause", columnDefinition = "TEXT")
    private String rootCause;

    @Column(name = "opened_at", nullable = false)
    private Instant openedAt = Instant.now();

    @Column(name = "closed_at")
    private Instant closedAt;

    public IncidentHistory() {}

    public IncidentHistory(Long id, String tenantId, String incidentNumber, String title, String serviceName,
                           AlertSeverity severity, IncidentStatus status, String assignedTo, String rootCause,
                           Instant openedAt, Instant closedAt) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.incidentNumber = incidentNumber;
        this.title = title;
        this.serviceName = serviceName;
        this.severity = severity;
        this.status = status != null ? status : IncidentStatus.OPEN;
        this.assignedTo = assignedTo;
        this.rootCause = rootCause;
        this.openedAt = openedAt != null ? openedAt : Instant.now();
        this.closedAt = closedAt;
    }

    public static IncidentHistoryBuilder builder() {
        return new IncidentHistoryBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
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

    public static class IncidentHistoryBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String incidentNumber;
        private String title;
        private String serviceName;
        private AlertSeverity severity;
        private IncidentStatus status = IncidentStatus.OPEN;
        private String assignedTo;
        private String rootCause;
        private Instant openedAt = Instant.now();
        private Instant closedAt;

        IncidentHistoryBuilder() {}

        public IncidentHistoryBuilder id(Long id) { this.id = id; return this; }
        public IncidentHistoryBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public IncidentHistoryBuilder incidentNumber(String incidentNumber) { this.incidentNumber = incidentNumber; return this; }
        public IncidentHistoryBuilder title(String title) { this.title = title; return this; }
        public IncidentHistoryBuilder serviceName(String serviceName) { this.serviceName = serviceName; return this; }
        public IncidentHistoryBuilder severity(AlertSeverity severity) { this.severity = severity; return this; }
        public IncidentHistoryBuilder status(IncidentStatus status) { this.status = status; return this; }
        public IncidentHistoryBuilder assignedTo(String assignedTo) { this.assignedTo = assignedTo; return this; }
        public IncidentHistoryBuilder rootCause(String rootCause) { this.rootCause = rootCause; return this; }
        public IncidentHistoryBuilder openedAt(Instant openedAt) { this.openedAt = openedAt; return this; }
        public IncidentHistoryBuilder closedAt(Instant closedAt) { this.closedAt = closedAt; return this; }

        public IncidentHistory build() {
            return new IncidentHistory(id, tenantId, incidentNumber, title, serviceName, severity, status, assignedTo, rootCause, openedAt, closedAt);
        }
    }
}
