package com.riseup.notification.controller;

import com.riseup.notification.dto.NotificationPreferenceDTO;
import com.riseup.notification.security.UserPrincipal;
import com.riseup.notification.service.NotificationPreferenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/preferences")
@RequiredArgsConstructor
public class NotificationPreferenceController {

    private final NotificationPreferenceService preferenceService;

    @GetMapping
    public ResponseEntity<List<NotificationPreferenceDTO>> getUserPreferences(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(preferenceService.getUserPreferences(principal.getId()));
    }

    @PutMapping
    public ResponseEntity<NotificationPreferenceDTO> updatePreference(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody NotificationPreferenceDTO dto) {
        return ResponseEntity.ok(preferenceService.updatePreference(principal.getId(), dto));
    }
}
