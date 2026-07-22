package com.riseup.market.kafka.event;

import com.riseup.backend.kafka.event.BaseEvent;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class MarketStatusChangedEvent extends BaseEvent {
    private String marketStatus;
    
    @Builder.Default
    private int version = 1;
}
