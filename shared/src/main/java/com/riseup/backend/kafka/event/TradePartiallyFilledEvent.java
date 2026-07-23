package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TradePartiallyFilledEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private String symbol;
    private int filledQuantity;
    private int remainingQuantity;
    private BigDecimal executionPrice;
    private String tradeReference;
}
