package com.riseup.monitoring.repository;

import com.riseup.monitoring.entity.IncidentHistory;
import com.riseup.monitoring.entity.enums.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IncidentHistoryRepository extends JpaRepository<IncidentHistory, Long> {
    Optional<IncidentHistory> findByIncidentNumber(String incidentNumber);
    List<IncidentHistory> findByStatus(IncidentStatus status);
    List<IncidentHistory> findByServiceNameOrderByOpenedAtDesc(String serviceName);
}
