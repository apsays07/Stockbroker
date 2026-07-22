package com.riseup.auth.dto.response;

public record LoginResponse(
    UserResponse userResponse,
    String accessToken,
    String refreshToken
) {}
