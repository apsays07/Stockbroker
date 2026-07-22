package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class WalletReservedEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private BigDecimal amount;
    private boolean matched;
    private String symbol;
    private int quantity;
    private String direction;
}
