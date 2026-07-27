package com.riseup.backend.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AdminUserNoteRequest(
    @NotBlank(message = "Note content cannot be blank")
    @Schema(example = "User reported failed withdrawals.")
    String note
) {}
