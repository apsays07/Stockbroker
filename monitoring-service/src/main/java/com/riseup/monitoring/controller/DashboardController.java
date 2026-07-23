package com.riseup.monitoring.controller;

import com.riseup.monitoring.dto.DashboardSnapshotDTO;
import com.riseup.monitoring.security.UserPrincipal;
import com.riseup.monitoring.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/monitoring/dashboards")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/{name}")
    public ResponseEntity<DashboardSnapshotDTO> getDashboard(@PathVariable String name,
                                                             @RequestParam(defaultValue = "1h") String window) {
        return ResponseEntity.ok(dashboardService.getDashboardSnapshot(name, window));
    }

    @PostMapping("/{name}/refresh")
    public ResponseEntity<DashboardSnapshotDTO> refreshDashboard(@PathVariable String name,
                                                                 @RequestParam(defaultValue = "1h") String window,
                                                                 @AuthenticationPrincipal UserPrincipal principal) {
        String actor = principal != null ? principal.getUsername() : "system";
        return ResponseEntity.ok(dashboardService.refreshDashboardSnapshot(name, window, actor));
    }
}
