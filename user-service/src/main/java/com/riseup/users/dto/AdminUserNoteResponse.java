package com.riseup.users.dto;

import java.time.Instant;

public record AdminUserNoteResponse(
    Long id,
    String note,
    String createdBy,
    Instant createdAt
) {}
