package com.riseup.monitoring.controller;

import com.riseup.monitoring.dto.AlertDTO;
import com.riseup.monitoring.security.UserPrincipal;
import com.riseup.monitoring.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring/alerts")
public class AlertAdminController {

    private final AlertService alertService;

    public AlertAdminController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ResponseEntity<List<AlertDTO>> getActiveAlerts() {
        return ResponseEntity.ok(alertService.getActiveAlerts());
    }

    @PostMapping("/{id}/acknowledge")
    public ResponseEntity<AlertDTO> acknowledgeAlert(@PathVariable Long id,
                                                    @AuthenticationPrincipal UserPrincipal principal) {
        String actor = principal != null ? principal.getUsername() : "system";
        return ResponseEntity.ok(alertService.acknowledgeAlert(id, actor));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<AlertDTO> resolveAlert(@PathVariable Long id,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        String actor = principal != null ? principal.getUsername() : "system";
        return ResponseEntity.ok(alertService.resolveAlert(id, actor));
    }
}
