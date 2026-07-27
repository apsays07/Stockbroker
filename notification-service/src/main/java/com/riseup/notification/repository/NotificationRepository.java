package com.riseup.notification.repository;

import com.riseup.notification.entity.Notification;
import com.riseup.notification.entity.enums.NotificationChannel;
import com.riseup.notification.entity.enums.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    List<Notification> findByUserIdAndReadStatusFalseAndChannelOrderByNotificationSequenceDesc(UUID userId, NotificationChannel channel);

    List<Notification> findByUserIdAndReadStatusFalseOrderByCreatedAtDesc(UUID userId);

    long countByUserIdAndReadStatusFalse(UUID userId);

    Optional<Notification> findByTenantIdAndUserIdAndEventIdAndChannelAndNotificationHash(
            String tenantId, UUID userId, String eventId, NotificationChannel channel, String notificationHash);

    @Query("SELECT COALESCE(MAX(n.notificationSequence), 0) FROM Notification n WHERE n.userId = :userId")
    Long findMaxSequenceByUserId(@Param("userId") UUID userId);

    @Modifying
    @Query("UPDATE Notification n SET n.readStatus = true, n.readAt = :now WHERE n.userId = :userId AND n.readStatus = false")
    int markAllAsReadForUser(@Param("userId") UUID userId, @Param("now") Instant now);

    @Modifying
    @Query("UPDATE Notification n SET n.status = :newStatus WHERE n.id = :id AND n.status = :expectedStatus AND n.version = :expectedVersion")
    int atomicStatusTransition(
            @Param("id") Long id,
            @Param("expectedStatus") NotificationStatus expectedStatus,
            @Param("newStatus") NotificationStatus newStatus,
            @Param("expectedVersion") Long expectedVersion);

    List<Notification> findByStatusAndNextRetryAtBefore(NotificationStatus status, Instant now);

    List<Notification> findByExpiresAtBefore(Instant now);
}
