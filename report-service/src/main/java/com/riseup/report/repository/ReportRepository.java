package com.riseup.report.repository;

import com.riseup.report.entity.Report;
import com.riseup.report.entity.enums.ReportJobStatus;
import com.riseup.report.entity.enums.ReportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<Report, String> {
    Page<Report> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    List<Report> findByStatusAndExpiresAtLessThanEqual(ReportJobStatus status, Instant now);
    List<Report> findByReportTypeAndCreatedAtLessThanEqual(ReportType reportType, Instant now);
}
