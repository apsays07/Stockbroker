package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SharesReservedEvent extends BaseEvent {
    private String orderReference;
    private String symbol;
    private int quantity;
    private String remarks;
}
