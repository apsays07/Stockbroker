package com.riseup.monitoring.service.impl;

import com.riseup.monitoring.audit.MonitoringAuditService;
import com.riseup.monitoring.dto.AlertRuleDTO;
import com.riseup.monitoring.dto.AlertRuleRequest;
import com.riseup.monitoring.entity.AlertRule;
import com.riseup.monitoring.exception.AlertNotFoundException;
import com.riseup.monitoring.repository.AlertRuleRepository;
import com.riseup.monitoring.service.AlertRuleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertRuleServiceImpl implements AlertRuleService {

    private final AlertRuleRepository ruleRepository;
    private final MonitoringAuditService auditService;

    public AlertRuleServiceImpl(AlertRuleRepository ruleRepository, MonitoringAuditService auditService) {
        this.ruleRepository = ruleRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public AlertRuleDTO createRule(AlertRuleRequest request, String performedBy) {
        AlertRule rule = AlertRule.builder()
                .ruleName(request.getRuleName())
                .serviceName(request.getServiceName())
                .metricName(request.getMetricName())
                .comparator(request.getComparator())
                .thresholdValue(request.getThresholdValue())
                .durationSeconds(request.getDurationSeconds())
                .severity(request.getSeverity())
                .version(1)
                .isEnabled(request.getIsEnabled())
                .build();

        rule = ruleRepository.save(rule);
        auditService.logAction("AlertRule", rule.getId().toString(), "CREATE_RULE", performedBy, "Created rule " + rule.getRuleName());
        return mapToDTO(rule);
    }

    @Override
    @Transactional
    public AlertRuleDTO updateRule(Long id, AlertRuleRequest request, String performedBy) {
        AlertRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new AlertNotFoundException("Alert rule not found with id: " + id));

        rule.setMetricName(request.getMetricName());
        rule.setComparator(request.getComparator());
        rule.setThresholdValue(request.getThresholdValue());
        rule.setDurationSeconds(request.getDurationSeconds());
        rule.setSeverity(request.getSeverity());
        rule.setIsEnabled(request.getIsEnabled());
        rule.setVersion(rule.getVersion() + 1);

        rule = ruleRepository.save(rule);
        auditService.logAction("AlertRule", rule.getId().toString(), "UPDATE_RULE", performedBy, "Updated rule to v" + rule.getVersion());
        return mapToDTO(rule);
    }

    @Override
    public List<AlertRuleDTO> getAllRules() {
        return ruleRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public AlertRuleDTO getRuleById(Long id) {
        AlertRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new AlertNotFoundException("Alert rule not found with id: " + id));
        return mapToDTO(rule);
    }

    @Override
    @Transactional
    public void deleteRule(Long id, String performedBy) {
        AlertRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new AlertNotFoundException("Alert rule not found with id: " + id));
        ruleRepository.delete(rule);
        auditService.logAction("AlertRule", id.toString(), "DELETE_RULE", performedBy, "Deleted rule " + rule.getRuleName());
    }

    private AlertRuleDTO mapToDTO(AlertRule rule) {
        return new AlertRuleDTO(rule.getId(), rule.getRuleName(), rule.getServiceName(), rule.getMetricName(),
                rule.getComparator(), rule.getThresholdValue(), rule.getDurationSeconds(), rule.getSeverity(),
                rule.getVersion(), rule.getIsEnabled());
    }
}
