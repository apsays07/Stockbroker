package com.riseup.notification.dto;

import com.riseup.notification.entity.enums.NotificationChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TemplateRequest(
        @NotBlank String templateKey,
        @NotNull NotificationChannel channel,
        String subjectFormat,
        @NotBlank String bodyContent,
        String locale
) {}
