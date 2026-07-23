package com.riseup.monitoring.service.impl;

import com.riseup.monitoring.dto.ServiceHealthDTO;
import com.riseup.monitoring.entity.ServiceHealth;
import com.riseup.monitoring.entity.enums.HealthStatus;
import com.riseup.monitoring.repository.ServiceHealthRepository;
import com.riseup.monitoring.service.HealthService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HealthServiceImpl implements HealthService {

    private final ServiceHealthRepository healthRepository;

    public HealthServiceImpl(ServiceHealthRepository healthRepository) {
        this.healthRepository = healthRepository;
    }

    @Override
    public List<ServiceHealthDTO> getAllServiceHealth() {
        return healthRepository.findAll().stream().map(this::mapToDTO).collect(Collectors.toList());
    }

    @Override
    public ServiceHealthDTO getServiceHealth(String serviceName) {
        ServiceHealth health = healthRepository.findByServiceName(serviceName)
                .orElseGet(() -> ServiceHealth.builder().serviceName(serviceName).status(HealthStatus.UP).healthScore(100).lastCheckAt(Instant.now()).build());
        return mapToDTO(health);
    }

    private ServiceHealthDTO mapToDTO(ServiceHealth health) {
        return new ServiceHealthDTO(health.getServiceName(), health.getStatus(), health.getHealthScore(),
                health.getDetailsJson(), health.getLastCheckAt());
    }
}
