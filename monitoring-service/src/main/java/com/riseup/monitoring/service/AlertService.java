package com.riseup.monitoring.service;

import com.riseup.monitoring.dto.AlertDTO;
import com.riseup.monitoring.entity.enums.AlertStatus;

import java.util.List;

public interface AlertService {
    List<AlertDTO> getActiveAlerts();
    AlertDTO acknowledgeAlert(Long alertId, String performedBy);
    AlertDTO resolveAlert(Long alertId, String performedBy);
}
