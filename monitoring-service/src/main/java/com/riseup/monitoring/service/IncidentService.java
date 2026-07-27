package com.riseup.monitoring.service;

import com.riseup.monitoring.dto.IncidentDTO;
import com.riseup.monitoring.entity.enums.AlertSeverity;

import java.util.List;

public interface IncidentService {
    IncidentDTO createIncident(String title, String serviceName, AlertSeverity severity, String performedBy);
    IncidentDTO getIncidentById(Long id);
    List<IncidentDTO> getActiveIncidents();
    IncidentDTO resolveIncident(Long id, String rootCause, String performedBy);
}
