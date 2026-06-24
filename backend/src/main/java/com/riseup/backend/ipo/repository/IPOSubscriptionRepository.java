package com.riseup.backend.ipo.repository;

import com.riseup.backend.ipo.domain.IPOSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface IPOSubscriptionRepository extends JpaRepository<IPOSubscription, Long> {

    List<IPOSubscription> findByUserId(UUID userId);

    List<IPOSubscription> findByIpoId(Long ipoId);
}
