package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class WalletReservationFailedEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private BigDecimal amount;
    private String reason;
}
