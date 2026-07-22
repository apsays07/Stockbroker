package com.riseup.auth.dto.request;

import com.riseup.auth.domain.OTPPurpose;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VerifyMobileOtpRequest(
    @NotBlank(message = "Phone number cannot be blank")
    @Schema(example = "9876543210")
    String phoneNumber,

    @NotBlank(message = "OTP code cannot be blank")
    @Schema(example = "123456")
    String otp,

    @NotNull(message = "Purpose cannot be null")
    @Schema(example = "MOBILE_VERIFICATION")
    OTPPurpose purpose
) {}
