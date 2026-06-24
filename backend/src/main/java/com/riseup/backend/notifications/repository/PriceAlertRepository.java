package com.riseup.backend.notifications.repository;

import com.riseup.backend.notifications.domain.PriceAlert;
import com.riseup.backend.core.constants.enums.PriceAlertType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {
    List<PriceAlert> findByIsActiveTrueAndTriggeredFalseAndIdGreaterThanOrderByIdAsc(Long lastId, Pageable pageable);
    Page<PriceAlert> findByUser_Id(UUID userId, Pageable pageable);
    Optional<PriceAlert> findByIdAndUser_Id(Long id, UUID userId);
    boolean existsByUser_IdAndStock_IdAndTargetPriceAndAlertTypeAndTriggeredFalse(
            UUID userId, Long stockId, BigDecimal targetPrice, PriceAlertType alertType
    );
}
