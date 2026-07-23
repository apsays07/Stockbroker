package com.riseup.monitoring.repository;

import com.riseup.monitoring.entity.DashboardSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DashboardSnapshotRepository extends JpaRepository<DashboardSnapshot, Long> {
    Optional<DashboardSnapshot> findTopByDashboardNameAndTimeWindowOrderByGeneratedAtDesc(String dashboardName, String timeWindow);
}
