package com.riseup.auth.service.impl;

import com.riseup.auth.service.AuditService;
import com.riseup.auth.service.OutboxService;
import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.domain.ExecutionCategory;
import com.riseup.backend.kafka.event.AuditEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditServiceImpl implements AuditService {

    private final OutboxService outboxService;

    @Override
    public void logAction(UUID userId, AuditActionType actionType, String details, String ipAddress) {
        log.info("Logging action: {} for user: {} details: {} IP: {}", actionType, userId, details, ipAddress);

        AuditEvent event = AuditEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType("audit.log")
                .timestamp(java.time.Instant.now())
                .userId(userId)
                .actionType(actionType)
                .details(details)
                .description(actionType.name())
                .ipAddress(ipAddress)
                .status(AuditStatus.SUCCESS)
                .module(AuditModule.AUTH)
                .executionCategory(ExecutionCategory.FAST)
                .build();

        outboxService.createOutboxEvent(event);
    }
}
