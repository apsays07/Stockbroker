package com.riseup.monitoring.controller;

import com.riseup.monitoring.dto.SlaRecordDTO;
import com.riseup.monitoring.security.UserPrincipal;
import com.riseup.monitoring.service.SlaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring/sla")
public class SlaController {

    private final SlaService slaService;

    public SlaController(SlaService slaService) {
        this.slaService = slaService;
    }

    @GetMapping("/{serviceName}")
    public ResponseEntity<List<SlaRecordDTO>> getSlaRecords(@PathVariable String serviceName) {
        return ResponseEntity.ok(slaService.getSlaRecordsByService(serviceName));
    }

    @PostMapping("/{serviceName}/recalculate")
    public ResponseEntity<SlaRecordDTO> recalculateSla(@PathVariable String serviceName,
                                                        @AuthenticationPrincipal UserPrincipal principal) {
        String actor = principal != null ? principal.getUsername() : "system";
        return ResponseEntity.ok(slaService.recalculateSla(serviceName, actor));
    }
}
