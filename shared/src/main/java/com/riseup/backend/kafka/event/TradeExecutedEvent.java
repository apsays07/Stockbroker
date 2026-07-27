package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TradeExecutedEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private String symbol;
    private int quantity;
    private BigDecimal executionPrice;
    private BigDecimal totalAmount;
    private String tradeReference;
}
