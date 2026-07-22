package com.riseup.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email must be valid")
    @Schema(example = "john.doe@example.com")
    String email,

    @NotBlank(message = "Password cannot be blank")
    @Schema(example = "SecurePass123!")
    String password
) {}
