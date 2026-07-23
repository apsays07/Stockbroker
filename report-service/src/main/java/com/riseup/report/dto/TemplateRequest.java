package com.riseup.report.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemplateRequest {

    @NotBlank(message = "templateKey is required")
    private String templateKey;

    private String locale = "en_US";

    private String headerLogoUri;

    private String watermarkText = "RISEUP CONFIDENTIAL";
}
