package com.riseup.notification.repository;

import com.riseup.notification.entity.NotificationRetry;
import com.riseup.notification.entity.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRetryRepository extends JpaRepository<NotificationRetry, Long> {

    Optional<NotificationRetry> findByNotificationId(Long notificationId);

    List<NotificationRetry> findByStatusAndNextRetryAtBefore(NotificationStatus status, Instant now);
}
