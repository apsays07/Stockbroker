package com.riseup.users.controller;

import com.riseup.users.dto.*;
import com.riseup.users.service.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Panel", description = "Endpoints for platform administration and analytics")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    @Operation(summary = "List Users", description = "Retrieves a paginated list of all users registered on the platform (Admin only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User list successfully retrieved"),
        @ApiResponse(responseCode = "403", description = "Access denied / admin role required")
    })
    public ResponseEntity<Page<AdminUserResponse>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        
        Pageable pageable = parsePageable(page, size, sort);
        return ResponseEntity.ok(adminUserService.listUsers(pageable));
    }

    @GetMapping("/search")
    @Operation(summary = "Search Users", description = "Filters users by email and/or name with pagination (Admin only)")
    public ResponseEntity<Page<AdminUserResponse>> searchUsers(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String verificationMethod,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        
        Pageable pageable = parsePageable(page, size, sort);
        return ResponseEntity.ok(adminUserService.searchUsers(email, name, status, verificationMethod, pageable));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get User Details", description = "Retrieves complete profile, wallet, and portfolio details for a user (Admin only)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User details retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<AdminUserDetailsResponse> getUserDetails(@PathVariable UUID userId) {
        return ResponseEntity.ok(adminUserService.getUserDetails(userId));
    }

    @PutMapping("/{userId}/suspend")
    @Operation(summary = "Suspend User", description = "Suspends a user account and records the suspension metadata (Admin only)")
    public ResponseEntity<AdminUserResponse> suspendUser(
            @PathVariable UUID userId,
            @Valid @RequestBody AdminUserSuspendRequest request,
            Principal principal) {
        
        String adminEmail = principal != null ? principal.getName() : "admin@riseup.com";
        return ResponseEntity.ok(adminUserService.suspendUser(userId, request.reason(), adminEmail));
    }

    @PutMapping("/{userId}/activate")
    @Operation(summary = "Activate User", description = "Restores a suspended or blocked user account back to ACTIVE status (Admin only)")
    public ResponseEntity<AdminUserResponse> activateUser(
            @PathVariable UUID userId,
            Principal principal) {

        String adminEmail = principal != null ? principal.getName() : "admin@riseup.com";
        return ResponseEntity.ok(adminUserService.activateUser(userId, adminEmail));
    }

    @GetMapping("/{userId}/activity")
    @Operation(summary = "Get User Activity Log", description = "Retrieves recent orders, wallet transactions, and notifications for a user (Admin only)")
    public ResponseEntity<AdminUserActivityResponse> getUserActivity(@PathVariable UUID userId) {
        return ResponseEntity.ok(adminUserService.getUserActivity(userId));
    }

    @PostMapping("/{userId}/notes")
    @Operation(summary = "Add Admin Note", description = "Appends an internal admin note/comment to a user record (Admin only)")
    public ResponseEntity<AdminUserNoteResponse> addUserNote(
            @PathVariable UUID userId,
            @Valid @RequestBody AdminUserNoteRequest request,
            Principal principal) {

        String adminEmail = principal != null ? principal.getName() : "admin@riseup.com";
        return ResponseEntity.ok(adminUserService.addUserNote(userId, request.note(), adminEmail));
    }

    @GetMapping("/{userId}/notes")
    @Operation(summary = "Get Admin Notes", description = "Retrieves all internal admin notes/comments for a user (Admin only)")
    public ResponseEntity<List<AdminUserNoteResponse>> getUserNotes(@PathVariable UUID userId) {
        return ResponseEntity.ok(adminUserService.getUserNotes(userId));
    }

    private Pageable parsePageable(int page, int size, String sort) {
        String[] parts = sort.split(",");
        String property = parts[0];
        Sort.Direction direction = Sort.Direction.DESC;
        if (parts.length > 1 && "asc".equalsIgnoreCase(parts[1])) {
            direction = Sort.Direction.ASC;
        }
        return PageRequest.of(page, size, Sort.by(direction, property));
    }
}
