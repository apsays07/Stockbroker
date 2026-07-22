package com.riseup.backend.audit.dto;

public record AuditExportResponse(
    String fileType,
    String fileName,
    String base64Content
) {}
