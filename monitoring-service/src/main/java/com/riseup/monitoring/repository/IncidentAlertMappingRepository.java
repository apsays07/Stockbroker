package com.riseup.monitoring.repository;

import com.riseup.monitoring.entity.IncidentAlertMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentAlertMappingRepository extends JpaRepository<IncidentAlertMapping, IncidentAlertMapping.IncidentAlertMappingId> {
    List<IncidentAlertMapping> findByIncidentId(Long incidentId);
    List<IncidentAlertMapping> findByAlertId(Long alertId);
}
