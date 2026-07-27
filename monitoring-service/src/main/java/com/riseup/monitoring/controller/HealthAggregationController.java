package com.riseup.monitoring.controller;

import com.riseup.monitoring.dto.ServiceHealthDTO;
import com.riseup.monitoring.service.HealthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring/health")
public class HealthAggregationController {

    private final HealthService healthService;

    public HealthAggregationController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping
    public ResponseEntity<List<ServiceHealthDTO>> getClusterHealth() {
        return ResponseEntity.ok(healthService.getAllServiceHealth());
    }

    @GetMapping("/{serviceName}")
    public ResponseEntity<ServiceHealthDTO> getServiceHealth(@PathVariable String serviceName) {
        return ResponseEntity.ok(healthService.getServiceHealth(serviceName));
    }
}
