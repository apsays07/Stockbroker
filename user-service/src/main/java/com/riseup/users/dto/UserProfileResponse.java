package com.riseup.users.dto;

import java.util.UUID;

public record UserProfileResponse(
    UUID userId,
    String email,
    String firstName,
    String lastName,
    String phone,
    String bio,
    String avatarUrl,
    String addressLine1,
    String addressLine2,
    String city,
    String state,
    String zipCode,
    String country
) {}
