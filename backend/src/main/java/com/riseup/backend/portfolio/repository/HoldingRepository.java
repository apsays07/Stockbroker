package com.riseup.backend.portfolio.repository;

import com.riseup.backend.portfolio.domain.Holding;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HoldingRepository extends JpaRepository<Holding, Long> {

    Optional<Holding> findByUser_IdAndStock_Id(UUID userId, Long stockId);

    List<Holding> findByUser_Id(UUID userId);

    Page<Holding> findByUser_Id(UUID userId, Pageable pageable);

    long countByUser_Id(UUID userId);
}
