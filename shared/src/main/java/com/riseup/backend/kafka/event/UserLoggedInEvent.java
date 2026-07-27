package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserLoggedInEvent extends BaseEvent {
    private String email;
    private String ipAddress;
    private String device;
}
