package com.riseup.monitoring.service.impl;

import com.riseup.monitoring.audit.MonitoringAuditService;
import com.riseup.monitoring.dto.DashboardSnapshotDTO;
import com.riseup.monitoring.entity.DashboardSnapshot;
import com.riseup.monitoring.repository.DashboardSnapshotRepository;
import com.riseup.monitoring.service.DashboardService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final DashboardSnapshotRepository dashboardRepository;
    private final StringRedisTemplate redisTemplate;
    private final MonitoringAuditService auditService;

    public DashboardServiceImpl(DashboardSnapshotRepository dashboardRepository,
                                 StringRedisTemplate redisTemplate,
                                 MonitoringAuditService auditService) {
        this.dashboardRepository = dashboardRepository;
        this.redisTemplate = redisTemplate;
        this.auditService = auditService;
    }

    @Override
    public DashboardSnapshotDTO getDashboardSnapshot(String dashboardName, String timeWindow) {
        String cacheKey = "dashboard:" + dashboardName + ":" + timeWindow;
        String cachedJson = redisTemplate.opsForValue().get(cacheKey);

        if (cachedJson != null) {
            return new DashboardSnapshotDTO(dashboardName, timeWindow, cachedJson, Instant.now());
        }

        DashboardSnapshot snapshot = dashboardRepository.findTopByDashboardNameAndTimeWindowOrderByGeneratedAtDesc(dashboardName, timeWindow)
                .orElseGet(() -> createMockSnapshot(dashboardName, timeWindow));

        redisTemplate.opsForValue().set(cacheKey, snapshot.getSnapshotJson(), Duration.ofMinutes(5));
        return new DashboardSnapshotDTO(snapshot.getDashboardName(), snapshot.getTimeWindow(), snapshot.getSnapshotJson(), snapshot.getGeneratedAt());
    }

    @Override
    @Transactional
    public DashboardSnapshotDTO refreshDashboardSnapshot(String dashboardName, String timeWindow, String performedBy) {
        String cacheKey = "dashboard:" + dashboardName + ":" + timeWindow;
        redisTemplate.delete(cacheKey);

        DashboardSnapshot snapshot = createMockSnapshot(dashboardName, timeWindow);
        snapshot = dashboardRepository.save(snapshot);

        redisTemplate.opsForValue().set(cacheKey, snapshot.getSnapshotJson(), Duration.ofMinutes(5));
        auditService.logAction("DashboardSnapshot", snapshot.getId().toString(), "REFRESH_DASHBOARD", performedBy, "Refreshed dashboard " + dashboardName);
        return new DashboardSnapshotDTO(snapshot.getDashboardName(), snapshot.getTimeWindow(), snapshot.getSnapshotJson(), snapshot.getGeneratedAt());
    }

    private DashboardSnapshot createMockSnapshot(String name, String window) {
        String json = "{\"dashboard\":\"" + name + "\",\"window\":\"" + window + "\",\"status\":\"UP\",\"activeNodes\":12}";
        return DashboardSnapshot.builder()
                .dashboardName(name)
                .timeWindow(window)
                .snapshotJson(json)
                .generatedAt(Instant.now())
                .build();
    }
}
