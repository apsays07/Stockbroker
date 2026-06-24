package com.riseup.backend.audit.service;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditLog;

import java.util.List;
import java.util.UUID;

public interface AuditService {
    void logAction(UUID userId, AuditActionType actionType, String details, String ipAddress);
    List<AuditLog> getUserAuditLogs(UUID userId);
}
