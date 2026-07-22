package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TradeExecutionFailedEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private String symbol;
    private int quantity;
    private BigDecimal totalAmount;
    private String reason;
}
