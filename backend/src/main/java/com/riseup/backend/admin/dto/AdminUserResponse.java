package com.riseup.backend.admin.dto;

import java.time.Instant;
import java.util.UUID;

public record AdminUserResponse(
    UUID id,
    String email,
    String fullName,
    String role,
    String status,
    String suspensionReason,
    Instant suspendedAt,
    String suspendedBy,
    Instant createdAt,
    Instant updatedAt,
    String verificationMethod,
    boolean emailVerified,
    boolean mobileVerified,
    Instant verificationDate,
    int failedOtpAttempts
) {}
