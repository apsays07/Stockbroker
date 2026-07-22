package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class WithdrawalCompletedEvent extends BaseEvent {
    private BigDecimal amount;
    private String transactionReference;
}
