package com.riseup.monitoring.service;

import com.riseup.monitoring.dto.DashboardSnapshotDTO;

public interface DashboardService {
    DashboardSnapshotDTO getDashboardSnapshot(String dashboardName, String timeWindow);
    DashboardSnapshotDTO refreshDashboardSnapshot(String dashboardName, String timeWindow, String performedBy);
}
