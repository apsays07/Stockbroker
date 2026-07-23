package com.riseup.notification.dispatcher;

import com.riseup.notification.entity.NotificationPreference;
import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationPriority;
import com.riseup.notification.repository.NotificationPreferenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Component
public class PreferenceEvaluator {

    private static final Logger log = LoggerFactory.getLogger(PreferenceEvaluator.class);

    private final NotificationPreferenceRepository preferenceRepository;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public PreferenceEvaluator(NotificationPreferenceRepository preferenceRepository) {
        this.preferenceRepository = preferenceRepository;
    }

    public boolean isNotificationAllowed(String tenantId, UUID userId, NotificationChannel channel, NotificationCategory category, NotificationPriority priority) {
        if (priority == NotificationPriority.HIGH && (category == NotificationCategory.SECURITY || category == NotificationCategory.PRICE_ALERT)) {
            return true;
        }

        Optional<NotificationPreference> prefOpt = preferenceRepository.findByTenantIdAndUserIdAndChannelAndCategory(tenantId, userId, channel, category);
        if (prefOpt.isPresent()) {
            NotificationPreference pref = prefOpt.get();
            if (!Boolean.TRUE.equals(pref.getEnabled())) {
                log.info("Notification blocked by preference for user {} channel {} category {}", userId, channel, category);
                return false;
            }

            if (pref.getQuietHoursStart() != null && pref.getQuietHoursEnd() != null) {
                try {
                    LocalTime start = LocalTime.parse(pref.getQuietHoursStart(), TIME_FORMATTER);
                    LocalTime end = LocalTime.parse(pref.getQuietHoursEnd(), TIME_FORMATTER);
                    LocalTime now = LocalTime.now();

                    boolean inQuietHours;
                    if (start.isBefore(end)) {
                        inQuietHours = !now.isBefore(start) && !now.isAfter(end);
                    } else {
                        inQuietHours = !now.isBefore(start) || !now.isAfter(end);
                    }

                    if (inQuietHours) {
                        log.info("Notification blocked during quiet hours for user {}", userId);
                        return false;
                    }
                } catch (Exception e) {
                    log.warn("Failed to parse quiet hours for user {}: {}", userId, e.getMessage());
                }
            }
        }

        return true;
    }
}
