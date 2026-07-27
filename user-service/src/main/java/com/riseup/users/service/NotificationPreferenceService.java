package com.riseup.users.service;

import com.riseup.users.domain.User;
import com.riseup.users.domain.UserPreference;
import com.riseup.users.dto.NotificationPreferenceRequest;

public interface NotificationPreferenceService {
    UserPreference getPreferences(User user);
    UserPreference updatePreferences(User user, NotificationPreferenceRequest request);
}
