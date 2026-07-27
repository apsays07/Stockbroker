package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TradeSettlementCompletedEvent extends BaseEvent {
    private String tradeReference;
    private String symbol;
}
