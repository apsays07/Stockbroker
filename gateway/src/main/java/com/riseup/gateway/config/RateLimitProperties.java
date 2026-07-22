package com.riseup.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "gateway.rate-limit")
public class RateLimitProperties {
    private int anonymous = 100;
    private int authenticated = 1000;
}
