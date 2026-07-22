package com.riseup.auth.dto.request;

import com.riseup.backend.auth.domain.VerificationMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @NotBlank(message = "First name cannot be blank")
    @Schema(example = "John")
    String firstName,

    @NotBlank(message = "Last name cannot be blank")
    @Schema(example = "Doe")
    String lastName,

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email must be valid")
    @Schema(example = "john.doe@example.com")
    String email,

    @NotBlank(message = "Phone number cannot be blank")
    @Schema(example = "9876543210")
    String phone,

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Schema(example = "SecurePass123!")
    String password,

    @Schema(example = "EMAIL", description = "Preferred verification method (EMAIL or MOBILE)")
    VerificationMethod verificationMethod
) {}
