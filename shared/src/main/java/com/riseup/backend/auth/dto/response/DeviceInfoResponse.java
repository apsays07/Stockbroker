package com.riseup.backend.auth.dto.response;

public record DeviceInfoResponse(
    String deviceName,
    String browser,
    String operatingSystem,
    String rawUserAgent
) {}
