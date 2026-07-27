package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserRegisteredEvent extends BaseEvent {
    private String email;
    private String name;
    private String phone;
    private String preferredVerificationMethod;
}
