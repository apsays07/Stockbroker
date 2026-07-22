package com.riseup.users.controller;

import com.riseup.users.domain.User;
import com.riseup.users.dto.UserProfileRequest;
import com.riseup.users.dto.UserProfileResponse;
import com.riseup.users.repository.UserRepository;
import com.riseup.users.service.UserProfileService;
import com.riseup.users.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/profile")
@Tag(name = "User Profile", description = "Endpoints to view and update user profile information")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService profileService;
    private final UserRepository userRepository;

    private User getAuthenticatedUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new IllegalArgumentException("User not authenticated");
        }
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @GetMapping
    @Operation(summary = "Get User Profile", description = "Returns profile details of the authenticated user")
    public ResponseEntity<com.riseup.backend.core.dto.ApiResponse<UserProfileResponse>> getProfile(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        UserProfileResponse response = profileService.getProfile(user);
        return ResponseEntity.ok(com.riseup.backend.core.dto.ApiResponse.success(response, "User profile retrieved successfully"));
    }

    @PutMapping
    @Operation(summary = "Update User Profile", description = "Updates profile details of the authenticated user")
    public ResponseEntity<com.riseup.backend.core.dto.ApiResponse<UserProfileResponse>> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UserProfileRequest request) {
        User user = getAuthenticatedUser(authentication);
        UserProfileResponse response = profileService.updateProfile(user, request);
        return ResponseEntity.ok(com.riseup.backend.core.dto.ApiResponse.success(response, "User profile updated successfully"));
    }

    @PostMapping(value = "/avatar", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload User Avatar", description = "Uploads a profile picture and returns the updated profile")
    public ResponseEntity<com.riseup.backend.core.dto.ApiResponse<UserProfileResponse>> uploadAvatar(
            Authentication authentication,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        User user = getAuthenticatedUser(authentication);
        UserProfileResponse response = profileService.uploadAvatar(user, file);
        return ResponseEntity.ok(com.riseup.backend.core.dto.ApiResponse.success(response, "Avatar uploaded successfully"));
    }
}
