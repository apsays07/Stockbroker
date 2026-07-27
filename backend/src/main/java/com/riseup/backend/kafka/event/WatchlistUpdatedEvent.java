package com.riseup.backend.kafka.event;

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
}
