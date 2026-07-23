package com.riseup.notification.repository;

import com.riseup.notification.entity.NotificationPreference;
import com.riseup.notification.entity.enums.NotificationCategory;
import com.riseup.notification.entity.enums.NotificationChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {

    List<NotificationPreference> findByUserId(UUID userId);

    Optional<NotificationPreference> findByTenantIdAndUserIdAndChannelAndCategory(
            String tenantId, UUID userId, NotificationChannel channel, NotificationCategory category);
}
