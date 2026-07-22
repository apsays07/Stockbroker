package com.riseup.backend.kafka.event;

import lombok.*;
import lombok.experimental.SuperBuilder;
import java.time.Instant;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class UserKycUpdatedEvent extends BaseEvent {
    private String verificationStatus;
    private String providerReference;
    private Instant verifiedAt;
}
