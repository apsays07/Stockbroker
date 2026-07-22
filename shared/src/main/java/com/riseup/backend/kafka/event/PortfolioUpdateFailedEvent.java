package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class PortfolioUpdateFailedEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private String symbol;
    private int quantity;
    private String reason;
}
