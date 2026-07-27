package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class OrderPlacedEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private String symbol;
    private String orderType;
    private String direction;
    private Integer quantity;
    private BigDecimal price;
    private String status;
}
