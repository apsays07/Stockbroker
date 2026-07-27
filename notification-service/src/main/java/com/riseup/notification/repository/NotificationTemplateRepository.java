package com.riseup.notification.repository;

import com.riseup.notification.entity.NotificationTemplate;
import com.riseup.notification.entity.enums.NotificationChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {

    Optional<NotificationTemplate> findByTenantIdAndTemplateKeyAndVersionAndLocale(
            String tenantId, String templateKey, Integer version, String locale);

    Optional<NotificationTemplate> findTopByTenantIdAndTemplateKeyAndChannelAndIsActiveTrueOrderByVersionDesc(
            String tenantId, String templateKey, NotificationChannel channel);
}
