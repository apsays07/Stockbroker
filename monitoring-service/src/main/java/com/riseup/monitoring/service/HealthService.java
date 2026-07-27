package com.riseup.monitoring.service;

import com.riseup.monitoring.dto.ServiceHealthDTO;
import java.util.List;

public interface HealthService {
    List<ServiceHealthDTO> getAllServiceHealth();
    ServiceHealthDTO getServiceHealth(String serviceName);
}
