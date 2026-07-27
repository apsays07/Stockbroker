package com.riseup.report.repository;

import com.riseup.report.entity.ReportArchive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReportArchiveRepository extends JpaRepository<ReportArchive, Long> {
    Optional<ReportArchive> findByReportId(String reportId);
}
