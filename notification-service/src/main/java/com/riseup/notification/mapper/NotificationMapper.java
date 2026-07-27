package com.riseup.notification.mapper;

import com.riseup.notification.dto.NotificationDTO;
import com.riseup.notification.dto.NotificationPreferenceDTO;
import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.NotificationPreference;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationDTO toDTO(Notification notification) {
        if (notification == null) return null;
        return NotificationDTO.builder()
                .id(notification.getId())
                .tenantId(notification.getTenantId())
                .eventId(notification.getEventId())
                .userId(notification.getUserId())
                .channel(notification.getChannel() != null ? notification.getChannel().name() : null)
                .category(notification.getCategory() != null ? notification.getCategory().name() : null)
                .priority(notification.getPriority() != null ? notification.getPriority().name() : null)
                .recipient(notification.getRecipient())
                .subject(notification.getSubject())
                .content(notification.getContent())
                .notificationSequence(notification.getNotificationSequence())
                .status(notification.getStatus() != null ? notification.getStatus().name() : null)
                .readStatus(notification.getReadStatus())
                .readAt(notification.getReadAt())
                .createdAt(notification.getCreatedAt())
                .build();
    }

    public NotificationPreferenceDTO toPreferenceDTO(NotificationPreference preference) {
        if (preference == null) return null;
        return NotificationPreferenceDTO.builder()
                .id(preference.getId())
                .userId(preference.getUserId())
                .channel(preference.getChannel() != null ? preference.getChannel().name() : null)
                .category(preference.getCategory() != null ? preference.getCategory().name() : null)
                .enabled(preference.getEnabled())
                .quietHoursStart(preference.getQuietHoursStart())
                .quietHoursEnd(preference.getQuietHoursEnd())
                .build();
    }
}
