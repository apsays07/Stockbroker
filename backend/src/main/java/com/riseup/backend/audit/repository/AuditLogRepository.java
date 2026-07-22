package com.riseup.backend.audit.repository;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditLog;
import com.riseup.backend.audit.domain.AuditStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long>, JpaSpecificationExecutor<AuditLog> {

    List<AuditLog> findByUserId(UUID userId);

    Page<AuditLog> findByUserId(UUID userId, Pageable pageable);

    List<AuditLog> findByActionType(AuditActionType actionType);

    long countByStatus(AuditStatus status);

    long countByDescription(String description);

    long countByActionType(AuditActionType actionType);

    long countByActionTypeAndStatus(AuditActionType actionType, AuditStatus status);

    long countByActionTypeAndCreatedAtAfter(AuditActionType actionType, Instant timestamp);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.actionType IN :actionTypes AND a.createdAt > :timestamp")
    long countByActionTypeInAndCreatedAtAfter(@Param("actionTypes") List<AuditActionType> actionTypes, @Param("timestamp") Instant timestamp);

    @Query("SELECT a.user.id, a.user.email, COUNT(a) as cnt FROM AuditLog a WHERE a.user IS NOT NULL GROUP BY a.user.id, a.user.email ORDER BY cnt DESC")
    List<Object[]> findMostActiveUsers(Pageable pageable);

    @Modifying
    @Query("DELETE FROM AuditLog a WHERE a.createdAt < :cutoff")
    void deleteLogsBefore(@Param("cutoff") Instant cutoff);
}
