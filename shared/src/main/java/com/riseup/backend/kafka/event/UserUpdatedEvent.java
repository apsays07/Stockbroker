package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserUpdatedEvent extends BaseEvent {
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String status;
    private Set<String> roles;
    private String suspensionReason;
    private String suspendedBy;
}
