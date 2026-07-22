package com.riseup.backend.audit.dto;

import java.util.UUID;

public record UserActivityCount(
    UUID userId,
    String email,
    long count
) {}
