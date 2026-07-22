package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.Set;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserCreatedEvent extends BaseEvent {
    private String email;
    private Set<String> roles;
    private String status;
    private boolean enabled;
    private String verificationMethod;
    private boolean emailVerified;
    private boolean mobileVerified;
    private java.time.Instant verificationDate;
    private int failedOtpAttempts;
}
