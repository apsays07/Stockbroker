package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NotificationFailedEvent extends BaseEvent {
    private Long notificationId;
    private String channel;
    private String recipient;
    private String reason;
}
