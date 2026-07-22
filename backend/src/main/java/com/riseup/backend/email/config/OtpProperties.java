package com.riseup.backend.email.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "otp")
@Getter
@Setter
public class OtpProperties {
    private int expiryMinutes = 10;
    private int maxAttempts = 5;
    private int resendLimitSeconds = 60;

    private int mobileExpiryMinutes = 5;
    private int mobileMaxAttempts = 5;
    private int mobileResendLimitSeconds = 60;
    private int mobileMaxResendsPerHour = 5;
}
