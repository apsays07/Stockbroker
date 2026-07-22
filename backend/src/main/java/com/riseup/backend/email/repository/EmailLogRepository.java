package com.riseup.backend.email.repository;

import com.riseup.backend.email.domain.EmailLog;
import com.riseup.backend.email.domain.EmailStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

    List<EmailLog> findByStatusAndRetryCountLessThan(EmailStatus status, int maxRetries);

    Page<EmailLog> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(EmailStatus status);

    long countByRetryCountGreaterThan(int count);

    @Query("SELECT AVG(el.durationMs) FROM EmailLog el WHERE el.status = 'SENT'")
    Double getAverageSendTime();

    @Modifying
    @Query("DELETE FROM EmailLog el WHERE el.createdAt < :cutoff")
    void deleteLogsBefore(@Param("cutoff") Instant cutoff);
}
