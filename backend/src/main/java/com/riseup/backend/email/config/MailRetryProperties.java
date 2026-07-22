package com.riseup.backend.email.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "mail.retry")
@Getter
@Setter
public class MailRetryProperties {
    private int maxAttempts = 3;
}
