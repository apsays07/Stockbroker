package com.riseup.auth.service;

import com.riseup.backend.audit.domain.AuditActionType;
import java.util.UUID;

public interface AuditService {
    void logAction(UUID userId, AuditActionType actionType, String details, String ipAddress);
}
