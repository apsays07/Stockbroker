package com.riseup.backend.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AdminUserSuspendRequest(
    @NotBlank(message = "Suspension reason is required")
    @Schema(example = "Suspicious trading activity")
    String reason
) {}
