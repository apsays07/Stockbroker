package com.riseup.notification.audit;

import com.riseup.notification.entity.AuditLog;
import com.riseup.notification.repository.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationAuditService {

    private static final Logger log = LoggerFactory.getLogger(NotificationAuditService.class);

    private final AuditLogRepository auditLogRepository;

    public NotificationAuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void logAction(String entityType, String entityId, String action, String performedBy, String details) {
        try {
            AuditLog logEntity = AuditLog.builder()
                    .entityType(entityType)
                    .entityId(entityId)
                    .action(action)
                    .performedBy(performedBy)
                    .details(details)
                    .build();
            auditLogRepository.save(logEntity);
        } catch (Exception e) {
            log.error("Failed to persist audit log: {}", e.getMessage());
        }
    }
}
