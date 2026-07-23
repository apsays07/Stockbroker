package com.riseup.notification.repository;

import com.riseup.notification.entity.NotificationArchive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationArchiveRepository extends JpaRepository<NotificationArchive, Long> {
    List<NotificationArchive> findByUserId(UUID userId);
}
