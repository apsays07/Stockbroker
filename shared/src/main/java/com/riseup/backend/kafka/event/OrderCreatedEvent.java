package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class OrderCreatedEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private String symbol;
    private int quantity;
    private BigDecimal price;
    private String orderType;
    private String direction;
    private BigDecimal totalAmount;
}
