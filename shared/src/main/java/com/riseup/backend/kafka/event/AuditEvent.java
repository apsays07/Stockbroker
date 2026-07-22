package com.riseup.backend.kafka.event;

import com.riseup.backend.audit.domain.AuditActionType;
import com.riseup.backend.audit.domain.AuditModule;
import com.riseup.backend.audit.domain.AuditStatus;
import com.riseup.backend.audit.domain.ExecutionCategory;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class AuditEvent extends BaseEvent {
    private String email;
    private AuditActionType actionType;
    private String details;
    private String description;
    private String ipAddress;
    private String browser;
    private String operatingSystem;
    private String deviceName;
    private String requestId;
    private String endpoint;
    private String httpMethod;
    private Long executionTimeMs;
    private ExecutionCategory executionCategory;
    private String entityType;
    private String entityId;
    private String oldValue;
    private String newValue;
    private AuditStatus status;
    private String failureReason;
    private Integer httpStatus;
    private AuditModule module;
}
