package com.riseup.users.dto;

import jakarta.validation.constraints.NotBlank;

public record UserKycRequest(
    @NotBlank(message = "Document identifier is required")
    String documentId
) {}
