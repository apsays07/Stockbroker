package com.riseup.report.repository;

import com.riseup.report.entity.ReportDownloadHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportDownloadHistoryRepository extends JpaRepository<ReportDownloadHistory, Long> {
    List<ReportDownloadHistory> findByReportId(String reportId);
}
