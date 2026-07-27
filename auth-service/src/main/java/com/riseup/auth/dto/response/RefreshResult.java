package com.riseup.auth.dto.response;

public record RefreshResult(
    String accessToken,
    String refreshToken
) {}
