package com.riseup.backend.notifications.repository;

import com.riseup.backend.notifications.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByUser_IdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    long countByUser_IdAndIsReadFalse(UUID userId);
    Optional<Notification> findByIdAndUser_Id(Long id, UUID userId);
}
