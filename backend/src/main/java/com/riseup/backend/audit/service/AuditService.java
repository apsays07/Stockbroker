package com.riseup.backend.audit.service;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditLog;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.domain.ExecutionCategory;
import com.riseup.backend.audit.dto.AuditFilterRequest;
import com.riseup.backend.audit.dto.AuditLogResponse;
import com.riseup.backend.audit.dto.AuditStatisticsResponse;
import com.riseup.backend.auth.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface AuditService {
    
    // Existing method kept for backward compatibility
    void logAction(UUID userId, AuditActionType actionType, String details, String ipAddress);
    
    // Existing method kept for backward compatibility
    List<AuditLog> getUserAuditLogs(UUID userId);

    // Asynchronous isolated success logging
    void logSuccess(
            User user,
            AuditActionType actionType,
            String description,
            String ipAddress,
            String browser,
            String os,
            String deviceName,
            String requestId,
            String endpoint,
            String httpMethod,
            Long executionTimeMs,
            ExecutionCategory executionCategory,
            String entityType,
            String entityId,
            String oldValue,
            String newValue,
            Integer httpStatus,
            AuditModule module
    );

    // Asynchronous isolated failure logging
    void logFailure(
            User user,
            AuditActionType actionType,
            String description,
            String ipAddress,
            String browser,
            String os,
            String deviceName,
            String requestId,
            String endpoint,
            String httpMethod,
            Long executionTimeMs,
            ExecutionCategory executionCategory,
            String entityType,
            String entityId,
            String oldValue,
            String newValue,
            String failureReason,
            Integer httpStatus,
            AuditModule module
    );

    // Search and filtering with pagination
    Page<AuditLogResponse> search(AuditFilterRequest filter, Pageable pageable);

    // Dashboard analytics summary
    AuditStatisticsResponse getStatistics();

    // Streaming report exports
    byte[] exportCsv(AuditFilterRequest filter);
    byte[] exportPdf(AuditFilterRequest filter);

    // Configurable retention policy cleanup
    void cleanupOldAuditLogs();

    // Get specific log by ID
    AuditLogResponse getById(Long id);
}
