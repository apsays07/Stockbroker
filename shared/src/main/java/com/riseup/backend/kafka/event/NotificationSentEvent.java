package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NotificationSentEvent extends BaseEvent {
    private Long orderId;
    private String orderReference;
    private String notificationType;
    private Long notificationId;
    private String channel;
    private String recipient;
}
