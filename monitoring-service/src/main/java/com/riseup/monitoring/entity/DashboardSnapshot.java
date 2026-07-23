package com.riseup.monitoring.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "dashboard_snapshot")
public class DashboardSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId = "riseup-enterprise";

    @Column(name = "dashboard_name", nullable = false, length = 100)
    private String dashboardName;

    @Column(name = "time_window", nullable = false, length = 20)
    private String timeWindow;

    @Column(name = "snapshot_json", nullable = false, columnDefinition = "TEXT")
    private String snapshotJson;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt = Instant.now();

    public DashboardSnapshot() {}

    public DashboardSnapshot(Long id, String tenantId, String dashboardName, String timeWindow,
                             String snapshotJson, Instant generatedAt) {
        this.id = id;
        this.tenantId = tenantId != null ? tenantId : "riseup-enterprise";
        this.dashboardName = dashboardName;
        this.timeWindow = timeWindow;
        this.snapshotJson = snapshotJson;
        this.generatedAt = generatedAt != null ? generatedAt : Instant.now();
    }

    public static DashboardSnapshotBuilder builder() {
        return new DashboardSnapshotBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getDashboardName() { return dashboardName; }
    public void setDashboardName(String dashboardName) { this.dashboardName = dashboardName; }
    public String getTimeWindow() { return timeWindow; }
    public void setTimeWindow(String timeWindow) { this.timeWindow = timeWindow; }
    public String getSnapshotJson() { return snapshotJson; }
    public void setSnapshotJson(String snapshotJson) { this.snapshotJson = snapshotJson; }
    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }

    public static class DashboardSnapshotBuilder {
        private Long id;
        private String tenantId = "riseup-enterprise";
        private String dashboardName;
        private String timeWindow;
        private String snapshotJson;
        private Instant generatedAt = Instant.now();

        DashboardSnapshotBuilder() {}

        public DashboardSnapshotBuilder id(Long id) { this.id = id; return this; }
        public DashboardSnapshotBuilder tenantId(String tenantId) { this.tenantId = tenantId; return this; }
        public DashboardSnapshotBuilder dashboardName(String dashboardName) { this.dashboardName = dashboardName; return this; }
        public DashboardSnapshotBuilder timeWindow(String timeWindow) { this.timeWindow = timeWindow; return this; }
        public DashboardSnapshotBuilder snapshotJson(String snapshotJson) { this.snapshotJson = snapshotJson; return this; }
        public DashboardSnapshotBuilder generatedAt(Instant generatedAt) { this.generatedAt = generatedAt; return this; }

        public DashboardSnapshot build() {
            return new DashboardSnapshot(id, tenantId, dashboardName, timeWindow, snapshotJson, generatedAt);
        }
    }
}
