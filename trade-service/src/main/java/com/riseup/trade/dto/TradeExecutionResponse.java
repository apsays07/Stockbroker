package com.riseup.trade.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TradeExecutionResponse(
        Long id,
        String transactionReference,
        String symbol,
        BigDecimal executionPrice,
        int quantity,
        BigDecimal totalAmount,
        BigDecimal brokerage,
        BigDecimal tax,
        String status,
        Instant createdAt
) {}
