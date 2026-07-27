package com.riseup.auth.dto.response;

import java.time.Instant;

public record SessionResponse(
    Long sessionId,
    String deviceName,
    String browser,
    String operatingSystem,
    String ipAddress,
    Instant loginTime,
    Instant lastUsedAt,
    Instant expiryDate,
    boolean currentSession
) {}
