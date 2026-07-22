package com.riseup.users.dto;

import java.time.Instant;
import java.util.UUID;

public record UserKycResponse(
    UUID userId,
    String documentId,
    String providerReference,
    String verificationStatus,
    Instant verifiedAt
) {}
