package com.riseup.backend.trades.dto.response;

import com.riseup.backend.core.constants.enums.TradeStatus;
import com.riseup.backend.core.constants.enums.TradeType;
import java.math.BigDecimal;
import java.time.Instant;

public record TradeHistoryResponse(
    Long tradeId,
    String tradeReference,
    String symbol,
    TradeType tradeType,
    Integer quantity,
    BigDecimal executionPrice,
    BigDecimal totalAmount,
    TradeStatus status,
    Instant createdAt
) {}
