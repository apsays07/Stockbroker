package com.riseup.users.controller;

import com.riseup.users.domain.User;
import com.riseup.users.domain.UserPreference;
import com.riseup.backend.core.dto.ApiResponse;
import com.riseup.users.dto.NotificationPreferenceRequest;
import com.riseup.users.dto.NotificationPreferenceResponse;
import com.riseup.users.repository.UserRepository;
import com.riseup.users.service.NotificationPreferenceService;
import com.riseup.users.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/preferences")
@Tag(name = "Notification Preferences", description = "Endpoints to view and update user email notification choices")
@RequiredArgsConstructor
public class NotificationPreferenceController {

    private final NotificationPreferenceService preferenceService;
    private final UserRepository userRepository;

    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new IllegalArgumentException("User not authenticated");
        }
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private NotificationPreferenceResponse toResponse(UserPreference pref) {
        return new NotificationPreferenceResponse(
                pref.isEmailEnabled(),
                pref.isOrderNotifications(),
                pref.isWalletNotifications(),
                pref.isPortfolioNotifications(),
                pref.isPriceAlertNotifications(),
                pref.isMarketingNotifications()
        );
    }

    @GetMapping
    @Operation(summary = "Get Notification Preferences", description = "Returns preference details of the authenticated user")
    public ResponseEntity<ApiResponse<NotificationPreferenceResponse>> getPreferences(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        UserPreference pref = preferenceService.getPreferences(user);
        return ResponseEntity.ok(ApiResponse.success(toResponse(pref), "Notification preferences retrieved successfully"));
    }

    @PutMapping
    @Operation(summary = "Update Notification Preferences", description = "Updates choice preferences of the authenticated user")
    public ResponseEntity<ApiResponse<NotificationPreferenceResponse>> updatePreferences(
            Authentication authentication,
            @Valid @RequestBody NotificationPreferenceRequest request) {
        User user = getAuthenticatedUser(authentication);
        UserPreference pref = preferenceService.updatePreferences(user, request);
        return ResponseEntity.ok(ApiResponse.success(toResponse(pref), "Notification preferences updated successfully"));
    }
}
