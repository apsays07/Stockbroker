package com.riseup.monitoring.controller;

import com.riseup.monitoring.dto.IncidentDTO;
import com.riseup.monitoring.entity.enums.AlertSeverity;
import com.riseup.monitoring.security.UserPrincipal;
import com.riseup.monitoring.service.IncidentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping
    public ResponseEntity<List<IncidentDTO>> getActiveIncidents() {
        return ResponseEntity.ok(incidentService.getActiveIncidents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentDTO> getIncidentById(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.getIncidentById(id));
    }

    @PostMapping
    public ResponseEntity<IncidentDTO> createIncident(@RequestParam String title,
                                                     @RequestParam String serviceName,
                                                     @RequestParam(defaultValue = "WARNING") AlertSeverity severity,
                                                     @AuthenticationPrincipal UserPrincipal principal) {
        String actor = principal != null ? principal.getUsername() : "system";
        return ResponseEntity.ok(incidentService.createIncident(title, serviceName, severity, actor));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<IncidentDTO> resolveIncident(@PathVariable Long id,
                                                       @RequestParam(defaultValue = "Issue mitigated and root cause analyzed") String rootCause,
                                                       @AuthenticationPrincipal UserPrincipal principal) {
        String actor = principal != null ? principal.getUsername() : "system";
        return ResponseEntity.ok(incidentService.resolveIncident(id, rootCause, actor));
    }
}
