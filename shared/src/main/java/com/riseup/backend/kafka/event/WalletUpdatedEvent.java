package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class WalletUpdatedEvent extends BaseEvent {
    private BigDecimal availableBalance;
    private BigDecimal blockedBalance;
}
