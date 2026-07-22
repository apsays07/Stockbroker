package com.riseup.users.service;

import com.riseup.users.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface AdminUserService {
    Page<AdminUserResponse> listUsers(Pageable pageable);
    Page<AdminUserResponse> searchUsers(String email, String name, String status, String verificationMethod, Pageable pageable);
    AdminUserDetailsResponse getUserDetails(UUID userId);
    AdminUserResponse suspendUser(UUID userId, String reason, String adminEmail);
    AdminUserResponse activateUser(UUID userId, String adminEmail);
    AdminUserActivityResponse getUserActivity(UUID userId);
    AdminUserNoteResponse addUserNote(UUID userId, String note, String adminEmail);
    List<AdminUserNoteResponse> getUserNotes(UUID userId);
}
