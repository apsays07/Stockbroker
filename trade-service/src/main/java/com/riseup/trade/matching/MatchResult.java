package com.riseup.trade.matching;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Result of a single match operation between a bid and an ask.
 */
@Data
@Builder
public class MatchResult {
    private BookEntry bidEntry;
    private BookEntry askEntry;
    private int matchedQuantity;
    private BigDecimal executionPrice;
}
