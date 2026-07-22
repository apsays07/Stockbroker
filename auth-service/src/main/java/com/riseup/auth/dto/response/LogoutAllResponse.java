package com.riseup.auth.dto.response;

public record LogoutAllResponse(
    String message,
    int revokedCount
) {}
