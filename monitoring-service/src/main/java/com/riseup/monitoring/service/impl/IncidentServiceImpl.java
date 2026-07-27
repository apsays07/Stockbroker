package com.riseup.monitoring.service.impl;

import com.riseup.monitoring.audit.MonitoringAuditService;
import com.riseup.monitoring.dto.IncidentDTO;
import com.riseup.monitoring.entity.IncidentHistory;
import com.riseup.monitoring.entity.enums.AlertSeverity;
import com.riseup.monitoring.entity.enums.IncidentStatus;
import com.riseup.monitoring.exception.IncidentNotFoundException;
import com.riseup.monitoring.repository.IncidentHistoryRepository;
import com.riseup.monitoring.service.IncidentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class IncidentServiceImpl implements IncidentService {

    private final IncidentHistoryRepository incidentRepository;
    private final MonitoringAuditService auditService;

    public IncidentServiceImpl(IncidentHistoryRepository incidentRepository, MonitoringAuditService auditService) {
        this.incidentRepository = incidentRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public IncidentDTO createIncident(String title, String serviceName, AlertSeverity severity, String performedBy) {
        String num = "INC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        IncidentHistory incident = IncidentHistory.builder()
                .incidentNumber(num)
                .title(title)
                .serviceName(serviceName)
                .severity(severity)
                .status(IncidentStatus.OPEN)
                .assignedTo(performedBy)
                .openedAt(Instant.now())
                .build();

        incident = incidentRepository.save(incident);
        auditService.logAction("IncidentHistory", incident.getId().toString(), "CREATE_INCIDENT", performedBy, "Opened incident " + num);
        return mapToDTO(incident);
    }

    @Override
    public IncidentDTO getIncidentById(Long id) {
        IncidentHistory incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException("Incident not found with id: " + id));
        return mapToDTO(incident);
    }

    @Override
    public List<IncidentDTO> getActiveIncidents() {
        return incidentRepository.findByStatus(IncidentStatus.OPEN).stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public IncidentDTO resolveIncident(Long id, String rootCause, String performedBy) {
        IncidentHistory incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException("Incident not found with id: " + id));
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setRootCause(rootCause);
        incident.setClosedAt(Instant.now());

        incident = incidentRepository.save(incident);
        auditService.logAction("IncidentHistory", id.toString(), "RESOLVE_INCIDENT", performedBy, "Resolved incident " + incident.getIncidentNumber());
        return mapToDTO(incident);
    }

    private IncidentDTO mapToDTO(IncidentHistory incident) {
        return new IncidentDTO(incident.getId(), incident.getIncidentNumber(), incident.getTitle(),
                incident.getServiceName(), incident.getSeverity(), incident.getStatus(), incident.getAssignedTo(),
                incident.getRootCause(), incident.getOpenedAt(), incident.getClosedAt(), List.of());
    }
}
