package com.riseup.monitoring.controller;

import com.riseup.monitoring.dto.AlertRuleDTO;
import com.riseup.monitoring.dto.AlertRuleRequest;
import com.riseup.monitoring.security.UserPrincipal;
import com.riseup.monitoring.service.AlertRuleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring/rules")
public class AlertRuleController {

    private final AlertRuleService ruleService;

    public AlertRuleController(AlertRuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping
    public ResponseEntity<List<AlertRuleDTO>> getAllRules() {
        return ResponseEntity.ok(ruleService.getAllRules());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlertRuleDTO> getRuleById(@PathVariable Long id) {
        return ResponseEntity.ok(ruleService.getRuleById(id));
    }

    @PostMapping
    public ResponseEntity<AlertRuleDTO> createRule(@Valid @RequestBody AlertRuleRequest request,
                                                   @AuthenticationPrincipal UserPrincipal principal) {
        String actor = principal != null ? principal.getUsername() : "system";
        return ResponseEntity.ok(ruleService.createRule(request, actor));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AlertRuleDTO> updateRule(@PathVariable Long id,
                                                   @Valid @RequestBody AlertRuleRequest request,
                                                   @AuthenticationPrincipal UserPrincipal principal) {
        String actor = principal != null ? principal.getUsername() : "system";
        return ResponseEntity.ok(ruleService.updateRule(id, request, actor));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id,
                                           @AuthenticationPrincipal UserPrincipal principal) {
        String actor = principal != null ? principal.getUsername() : "system";
        ruleService.deleteRule(id, actor);
        return ResponseEntity.noContent().build();
    }
}
