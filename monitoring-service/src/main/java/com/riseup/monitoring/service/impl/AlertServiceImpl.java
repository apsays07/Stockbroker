package com.riseup.monitoring.service.impl;

import com.riseup.monitoring.audit.MonitoringAuditService;
import com.riseup.monitoring.dto.AlertDTO;
import com.riseup.monitoring.entity.AlertHistory;
import com.riseup.monitoring.entity.enums.AlertStatus;
import com.riseup.monitoring.exception.AlertNotFoundException;
import com.riseup.monitoring.repository.AlertHistoryRepository;
import com.riseup.monitoring.service.AlertService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlertServiceImpl implements AlertService {

    private final AlertHistoryRepository alertRepository;
    private final MonitoringAuditService auditService;

    public AlertServiceImpl(AlertHistoryRepository alertRepository, MonitoringAuditService auditService) {
        this.alertRepository = alertRepository;
        this.auditService = auditService;
    }

    @Override
    public List<AlertDTO> getActiveAlerts() {
        return alertRepository.findByStatus(AlertStatus.ACTIVE).stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AlertDTO acknowledgeAlert(Long alertId, String performedBy) {
        AlertHistory alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new AlertNotFoundException("Alert not found with id: " + alertId));
        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        alert = alertRepository.save(alert);
        auditService.logAction("AlertHistory", alertId.toString(), "ACKNOWLEDGE_ALERT", performedBy, "Acknowledged alert " + alert.getAlertName());
        return mapToDTO(alert);
    }

    @Override
    @Transactional
    public AlertDTO resolveAlert(Long alertId, String performedBy) {
        AlertHistory alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new AlertNotFoundException("Alert not found with id: " + alertId));
        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(Instant.now());
        alert = alertRepository.save(alert);
        auditService.logAction("AlertHistory", alertId.toString(), "RESOLVE_ALERT", performedBy, "Resolved alert " + alert.getAlertName());
        return mapToDTO(alert);
    }

    private AlertDTO mapToDTO(AlertHistory alert) {
        return new AlertDTO(alert.getId(), alert.getRuleId(), alert.getIncidentId(), alert.getAlertName(),
                alert.getServiceName(), alert.getSeverity(), alert.getStatus(), alert.getSummary(),
                alert.getDetailsJson(), alert.getTriggeredAt(), alert.getResolvedAt());
    }
}
