package com.riseup.users.dto;

public record UserProfileRequest(
    String firstName,
    String lastName,
    String phone,
    String bio,
    String addressLine1,
    String addressLine2,
    String city,
    String state,
    String zipCode,
    String country
) {}
