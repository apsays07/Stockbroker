package com.riseup.trade.service;

import com.riseup.trade.repository.FeeConfigurationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calculates brokerage and tax charges using a database-first fee lookup
 * with fallback to config server and then application.properties defaults.
 */
@Component
@Slf4j
public class ChargeCalculator {

    private final FeeConfigurationRepository feeConfigurationRepository;
    private final BigDecimal defaultBrokerageRate;
    private final BigDecimal defaultTaxRate;

    public ChargeCalculator(
            FeeConfigurationRepository feeConfigurationRepository,
            @Value("${app.fees.brokerage-rate:0.0005}") BigDecimal defaultBrokerageRate,
            @Value("${app.fees.tax-rate:0.0001}") BigDecimal defaultTaxRate) {
        this.feeConfigurationRepository = feeConfigurationRepository;
        this.defaultBrokerageRate = defaultBrokerageRate;
        this.defaultTaxRate = defaultTaxRate;
    }

    public BigDecimal calculateBrokerage(BigDecimal totalAmount) {
        BigDecimal rate = feeConfigurationRepository.findByFeeTypeAndActiveTrue("BROKERAGE")
                .map(fee -> fee.getRate())
                .orElse(defaultBrokerageRate);
        return totalAmount.multiply(rate).setScale(4, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTax(BigDecimal totalAmount) {
        BigDecimal rate = feeConfigurationRepository.findByFeeTypeAndActiveTrue("TRANSACTION_TAX")
                .map(fee -> fee.getRate())
                .orElse(defaultTaxRate);
        return totalAmount.multiply(rate).setScale(4, RoundingMode.HALF_UP);
    }
}
