package com.riseup.notification.service;

import com.riseup.notification.dto.NotificationPreferenceDTO;

import java.util.List;
import java.util.UUID;

public interface NotificationPreferenceService {
    List<NotificationPreferenceDTO> getUserPreferences(UUID userId);
    NotificationPreferenceDTO updatePreference(UUID userId, NotificationPreferenceDTO dto);
}
