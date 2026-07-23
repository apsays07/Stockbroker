package com.riseup.monitoring.sla;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class AvailabilityCalculator {

    public BigDecimal calculateAvailability(long totalRequests, long errorRequests) {
        if (totalRequests <= 0) return new BigDecimal("100.000");
        long successRequests = Math.max(0, totalRequests - errorRequests);
        return BigDecimal.valueOf(successRequests)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalRequests), 3, RoundingMode.HALF_UP);
    }
}
