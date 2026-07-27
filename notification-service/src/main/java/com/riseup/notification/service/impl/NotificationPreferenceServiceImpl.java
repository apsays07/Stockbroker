package com.riseup.notification.service.impl;

import com.riseup.notification.dto.NotificationPreferenceDTO;
import com.riseup.notification.entity.NotificationPreference;
import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.mapper.NotificationMapper;
import com.riseup.notification.repository.NotificationPreferenceRepository;
import com.riseup.notification.service.NotificationPreferenceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class NotificationPreferenceServiceImpl implements NotificationPreferenceService {

    private static final Logger log = LoggerFactory.getLogger(NotificationPreferenceServiceImpl.class);

    private final NotificationPreferenceRepository preferenceRepository;
    private final NotificationMapper notificationMapper;

    public NotificationPreferenceServiceImpl(NotificationPreferenceRepository preferenceRepository, NotificationMapper notificationMapper) {
        this.preferenceRepository = preferenceRepository;
        this.notificationMapper = notificationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationPreferenceDTO> getUserPreferences(UUID userId) {
        return preferenceRepository.findByUserId(userId)
                .stream()
                .map(notificationMapper::toPreferenceDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public NotificationPreferenceDTO updatePreference(UUID userId, NotificationPreferenceDTO dto) {
        NotificationChannel channel = NotificationChannel.valueOf(dto.getChannel());
        NotificationCategory category = NotificationCategory.valueOf(dto.getCategory());

        Optional<NotificationPreference> existingOpt = preferenceRepository.findByTenantIdAndUserIdAndChannelAndCategory(
                "riseup-enterprise", userId, channel, category);

        NotificationPreference pref;
        if (existingOpt.isPresent()) {
            pref = existingOpt.get();
            pref.setEnabled(dto.getEnabled());
            pref.setQuietHoursStart(dto.getQuietHoursStart());
            pref.setQuietHoursEnd(dto.getQuietHoursEnd());
        } else {
            pref = NotificationPreference.builder()
                    .tenantId("riseup-enterprise")
                    .userId(userId)
                    .channel(channel)
                    .category(category)
                    .enabled(dto.getEnabled() != null ? dto.getEnabled() : true)
                    .quietHoursStart(dto.getQuietHoursStart())
                    .quietHoursEnd(dto.getQuietHoursEnd())
                    .build();
        }

        pref = preferenceRepository.save(pref);
        log.info("Updated notification preference for user {} channel {} category {} to enabled={}", userId, channel, category, pref.getEnabled());
        return notificationMapper.toPreferenceDTO(pref);
    }
}
