package com.riseup.auth.dto.request;

import com.riseup.backend.auth.domain.VerificationMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record UpdateVerificationMethodRequest(
    @Email(message = "Email must be valid")
    @Schema(example = "john.doe@example.com")
    String email,

    @NotNull(message = "Verification method cannot be null")
    @Schema(example = "MOBILE")
    VerificationMethod verificationMethod
) {}
