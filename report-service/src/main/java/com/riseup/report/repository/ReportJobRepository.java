package com.riseup.report.repository;

import com.riseup.report.entity.ReportJob;
import com.riseup.report.entity.enums.ReportJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ReportJobRepository extends JpaRepository<ReportJob, String> {
    List<ReportJob> findByStatusIn(List<ReportJobStatus> statuses);
    List<ReportJob> findByStatusAndNextRetryAtLessThanEqual(ReportJobStatus status, Instant now);

    @Modifying
    @Query("UPDATE ReportJob r SET r.status = :targetStatus, r.version = r.version + 1 WHERE r.id = :jobId AND r.status = :expectedStatus AND r.version = :expectedVersion")
    int atomicStatusTransition(
            @Param("jobId") String jobId,
            @Param("expectedStatus") ReportJobStatus expectedStatus,
            @Param("targetStatus") ReportJobStatus targetStatus,
            @Param("expectedVersion") Long expectedVersion
    );
}
