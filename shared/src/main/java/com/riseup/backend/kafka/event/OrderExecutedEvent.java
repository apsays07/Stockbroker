package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class OrderExecutedEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private String symbol;
    private String direction;
    private Integer quantity;
    private BigDecimal executionPrice;
    private BigDecimal totalValue;
    private String status;
}
