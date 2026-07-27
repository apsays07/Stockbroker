package com.riseup.trade.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
@ConfigurationProperties(prefix = "app.fees")
@Getter
@Setter
public class FeeConfiguration {

    private BigDecimal brokerageRate = new BigDecimal("0.0005");
    private BigDecimal taxRate = new BigDecimal("0.0001");
}
