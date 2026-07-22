package com.riseup.users.service.impl;

import com.riseup.users.client.BackendClient;
import com.riseup.users.domain.User;
import com.riseup.users.domain.UserNote;
import com.riseup.users.domain.UserProfile;
import com.riseup.users.domain.UserStatus;
import com.riseup.users.dto.*;
import com.riseup.users.repository.UserNoteRepository;
import com.riseup.users.repository.UserProfileRepository;
import com.riseup.users.repository.UserRepository;
import com.riseup.users.service.AdminUserService;
import com.riseup.users.service.OutboxService;
import com.riseup.users.specification.UserProfileSpecifications;
import com.riseup.users.exception.ResourceNotFoundException;
import com.riseup.backend.kafka.event.UserUpdatedEvent;
import com.riseup.backend.audit.annotation.Audit;
import com.riseup.backend.audit.domain.AuditActionType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserNoteRepository userNoteRepository;
    private final BackendClient backendClient;
    private final OutboxService outboxService;

    @Override
    @Transactional(readOnly = true)
    public Page<AdminUserResponse> listUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::mapToUserResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AdminUserResponse> searchUsers(String email, String name, String status, String verificationMethod, Pageable pageable) {
        // Query against UserProfile specifications (joins active/non-deleted users)
        return userProfileRepository.findAll(UserProfileSpecifications.filterActiveProfiles(email, name), pageable)
                .map(profile -> mapToUserResponse(profile.getUser()));
    }

    @Override
    @Transactional
    public AdminUserDetailsResponse getUserDetails(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Query monolith details via Feign client
        AdminWalletResponse wallet = backendClient.getUserWallet(userId);
        AdminPortfolioResponse portfolio = backendClient.getUserPortfolio(userId);
        List<AdminOrderResponse> recentOrders = backendClient.getUserOrders(userId);

        // Save auditing info dynamically via outbox or central interceptor
        log.info("Admin viewed user portfolio details for user id: {}", userId);

        return new AdminUserDetailsResponse(
                mapToUserResponse(user),
                wallet,
                portfolio,
                recentOrders
        );
    }

    @Override
    @Audit(action = AuditActionType.USER_SUSPENDED, entity = "USER", description = "Suspend user account")
    public AdminUserResponse suspendUser(UUID userId, String reason, String adminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setStatus(UserStatus.SUSPENDED);
        user.setVerificationMethod(reason); // Reuse fields if required, or store locally
        User saved = userRepository.save(user);

        // Publish replication update to Kafka outbox
        UserUpdatedEvent event = UserUpdatedEvent.builder()
                .userId(saved.getId())
                .email(saved.getEmail())
                .status("SUSPENDED")
                .roles(saved.getRoles())
                .suspensionReason(reason)
                .suspendedBy(adminEmail)
                .build();
        
        outboxService.saveEvent("USER", saved.getId().toString(), "user.updated", event);

        return mapToUserResponse(saved);
    }

    @Override
    @Audit(action = AuditActionType.USER_ACTIVATED, entity = "USER", description = "Activate user account")
    public AdminUserResponse activateUser(UUID userId, String adminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        user.setStatus(UserStatus.ACTIVE);
        User saved = userRepository.save(user);

        // Publish replication update to Kafka outbox
        UserUpdatedEvent event = UserUpdatedEvent.builder()
                .userId(saved.getId())
                .email(saved.getEmail())
                .status("ACTIVE")
                .roles(saved.getRoles())
                .build();

        outboxService.saveEvent("USER", saved.getId().toString(), "user.updated", event);

        return mapToUserResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminUserActivityResponse getUserActivity(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return backendClient.getUserActivity(userId);
    }

    @Override
    public AdminUserNoteResponse addUserNote(UUID userId, String note, String adminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        UserNote userNote = UserNote.builder()
                .user(user)
                .note(note)
                .createdBy(adminEmail)
                .build();
        UserNote saved = userNoteRepository.save(userNote);

        return new AdminUserNoteResponse(
                saved.getId(),
                saved.getNote(),
                saved.getCreatedBy(),
                saved.getCreatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserNoteResponse> getUserNotes(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return userNoteRepository.findByUserId(userId).stream()
                .map(n -> new AdminUserNoteResponse(
                        n.getId(),
                        n.getNote(),
                        n.getCreatedBy(),
                        n.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    private AdminUserResponse mapToUserResponse(User user) {
        UserProfile profile = userProfileRepository.findByUserId(user.getId()).orElse(null);
        String fullName = profile != null ? (profile.getFirstName() + " " + profile.getLastName()).trim() : "N/A";

        return new AdminUserResponse(
                user.getId(),
                user.getEmail(),
                fullName,
                user.getRoles().isEmpty() ? "USER" : user.getRoles().iterator().next(),
                user.getStatus().name(),
                null, // suspensionReason mapping
                null, // suspendedAt
                null, // suspendedBy
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getVerificationMethod() != null ? user.getVerificationMethod() : "EMAIL",
                user.isEmailVerified(),
                user.isMobileVerified(),
                user.getVerificationDate(),
                user.getFailedOtpAttempts()
        );
    }
}
