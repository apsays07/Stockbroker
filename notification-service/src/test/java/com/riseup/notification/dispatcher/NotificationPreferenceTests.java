package com.riseup.notification.dispatcher;

import com.riseup.notification.entity.NotificationPreference;
import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationPriority;
import com.riseup.notification.repository.NotificationPreferenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationPreferenceTests {

    @Mock
    private NotificationPreferenceRepository preferenceRepository;

    @InjectMocks
    private PreferenceEvaluator preferenceEvaluator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testAllowedByDefaultWhenNoPreferenceSet() {
        UUID userId = UUID.randomUUID();
        when(preferenceRepository.findByTenantIdAndUserIdAndChannelAndCategory(anyString(), eq(userId), any(), any()))
                .thenReturn(Optional.empty());

        boolean allowed = preferenceEvaluator.isNotificationAllowed("riseup-enterprise", userId, NotificationChannel.EMAIL, NotificationCategory.ORDER, NotificationPriority.NORMAL);

        assertTrue(allowed);
    }

    @Test
    void testDisallowedWhenPreferenceDisabled() {
        UUID userId = UUID.randomUUID();
        NotificationPreference pref = NotificationPreference.builder()
                .userId(userId)
                .channel(NotificationChannel.EMAIL)
                .category(NotificationCategory.MARKETING)
                .enabled(false)
                .build();

        when(preferenceRepository.findByTenantIdAndUserIdAndChannelAndCategory("riseup-enterprise", userId, NotificationChannel.EMAIL, NotificationCategory.MARKETING))
                .thenReturn(Optional.of(pref));

        boolean allowed = preferenceEvaluator.isNotificationAllowed("riseup-enterprise", userId, NotificationChannel.EMAIL, NotificationCategory.MARKETING, NotificationPriority.NORMAL);

        assertFalse(allowed);
    }

    @Test
    void testHighPrioritySecurityBypassesDisabledPreference() {
        UUID userId = UUID.randomUUID();

        boolean allowed = preferenceEvaluator.isNotificationAllowed("riseup-enterprise", userId, NotificationChannel.EMAIL, NotificationCategory.SECURITY, NotificationPriority.HIGH);

        assertTrue(allowed);
    }
}
