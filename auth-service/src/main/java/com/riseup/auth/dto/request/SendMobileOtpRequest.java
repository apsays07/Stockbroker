package com.riseup.auth.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record SendMobileOtpRequest(
    @NotBlank(message = "Phone number cannot be blank")
    @Schema(example = "9876543210")
    String phoneNumber
) {}
