package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ReservationCancelledEvent extends BaseEvent {
    private String transactionReference;
    private String orderReference;
    private BigDecimal amount;
    private String currency;
    private String remarks;
}
