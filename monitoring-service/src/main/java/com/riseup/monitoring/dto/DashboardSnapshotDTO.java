package com.riseup.monitoring.dto;

import java.time.Instant;

public class DashboardSnapshotDTO {
    private String dashboardName;
    private String timeWindow;
    private String snapshotJson;
    private Instant generatedAt;

    public DashboardSnapshotDTO() {}

    public DashboardSnapshotDTO(String dashboardName, String timeWindow, String snapshotJson, Instant generatedAt) {
        this.dashboardName = dashboardName;
        this.timeWindow = timeWindow;
        this.snapshotJson = snapshotJson;
        this.generatedAt = generatedAt;
    }

    public String getDashboardName() { return dashboardName; }
    public void setDashboardName(String dashboardName) { this.dashboardName = dashboardName; }
    public String getTimeWindow() { return timeWindow; }
    public void setTimeWindow(String timeWindow) { this.timeWindow = timeWindow; }
    public String getSnapshotJson() { return snapshotJson; }
    public void setSnapshotJson(String snapshotJson) { this.snapshotJson = snapshotJson; }
    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
}
