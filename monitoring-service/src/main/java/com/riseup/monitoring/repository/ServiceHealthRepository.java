package com.riseup.monitoring.repository;

import com.riseup.monitoring.entity.ServiceHealth;
import com.riseup.monitoring.entity.enums.HealthStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceHealthRepository extends JpaRepository<ServiceHealth, Long> {
    Optional<ServiceHealth> findByServiceName(String serviceName);
    List<ServiceHealth> findByStatus(HealthStatus status);
}
