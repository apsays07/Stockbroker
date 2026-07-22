package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class FundsCreditedEvent extends BaseEvent {
    private String transactionReference;
    private BigDecimal amount;
    private String currency;
    private String remarks;
}
