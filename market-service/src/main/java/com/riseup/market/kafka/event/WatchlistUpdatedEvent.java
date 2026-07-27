package com.riseup.market.kafka.event;

import com.riseup.backend.kafka.event.BaseEvent;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class WatchlistUpdatedEvent extends BaseEvent {
    private String symbol;
    private String action; // ADD / REMOVE
    @Builder.Default
    private int version = 1;
}
