package com.riseup.monitoring.repository;

import com.riseup.monitoring.entity.AlertHistory;
import com.riseup.monitoring.entity.enums.AlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertHistoryRepository extends JpaRepository<AlertHistory, Long> {
    List<AlertHistory> findByStatus(AlertStatus status);
    List<AlertHistory> findByServiceNameAndStatus(String serviceName, AlertStatus status);
    List<AlertHistory> findByIncidentId(Long incidentId);
}
