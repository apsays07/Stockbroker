package com.riseup.trade.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TradeHistoryResponse(
        Long id,
        String transactionReference,
        String symbol,
        String side,
        BigDecimal executionPrice,
        int filledQuantity,
        BigDecimal totalAmount,
        Instant executedAt
) {}
