package com.riseup.auth.dto.request;

import com.riseup.auth.domain.OTPPurpose;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ResendOtpRequest(
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,

    @NotNull(message = "Purpose is required")
    OTPPurpose purpose
) {}
