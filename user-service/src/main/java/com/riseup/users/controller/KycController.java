package com.riseup.users.controller;

import com.riseup.users.domain.User;
import com.riseup.users.dto.UserKycRequest;
import com.riseup.users.dto.UserKycResponse;
import com.riseup.users.repository.UserRepository;
import com.riseup.users.service.KycService;
import com.riseup.users.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/kyc")
@Tag(name = "KYC Verification", description = "Endpoints to initiate and check KYC status")
@RequiredArgsConstructor
public class KycController {

    private final KycService kycService;
    private final UserRepository userRepository;

    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new IllegalArgumentException("User not authenticated");
        }
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @GetMapping
    @Operation(summary = "Get KYC Status", description = "Checks the verification status of the authenticated user")
    public ResponseEntity<com.riseup.backend.core.dto.ApiResponse<UserKycResponse>> getKycStatus(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        UserKycResponse response = kycService.getKycStatus(user);
        return ResponseEntity.ok(com.riseup.backend.core.dto.ApiResponse.success(response, "KYC status retrieved successfully"));
    }

    @PostMapping
    @Operation(summary = "Initiate KYC Verification", description = "Triggers automatic mock KYC approval for the user")
    public ResponseEntity<com.riseup.backend.core.dto.ApiResponse<UserKycResponse>> initiateKyc(
            Authentication authentication,
            @Valid @RequestBody UserKycRequest request) {
        User user = getAuthenticatedUser(authentication);
        UserKycResponse response = kycService.initiateKyc(user, request);
        return ResponseEntity.ok(com.riseup.backend.core.dto.ApiResponse.success(response, "KYC verification initiated successfully"));
    }
}
