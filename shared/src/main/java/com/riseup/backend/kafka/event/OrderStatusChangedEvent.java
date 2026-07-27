package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.Instant;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class OrderStatusChangedEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private String previousStatus;
    private String newStatus;
    private Instant statusTimestamp;
    private String reason;
}
