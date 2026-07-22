package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserPreferenceUpdatedEvent extends BaseEvent {
    private boolean emailEnabled;
    private boolean orderNotifications;
    private boolean walletNotifications;
    private boolean portfolioNotifications;
    private boolean priceAlertNotifications;
    private boolean marketingNotifications;
}
