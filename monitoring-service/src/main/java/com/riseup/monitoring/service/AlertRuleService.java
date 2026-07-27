package com.riseup.monitoring.service;

import com.riseup.monitoring.dto.AlertRuleDTO;
import com.riseup.monitoring.dto.AlertRuleRequest;

import java.util.List;

public interface AlertRuleService {
    AlertRuleDTO createRule(AlertRuleRequest request, String performedBy);
    AlertRuleDTO updateRule(Long id, AlertRuleRequest request, String performedBy);
    List<AlertRuleDTO> getAllRules();
    AlertRuleDTO getRuleById(Long id);
    void deleteRule(Long id, String performedBy);
}
