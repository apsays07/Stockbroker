package com.riseup.trade.repository;

import com.riseup.trade.entity.FeeConfigurationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FeeConfigurationRepository extends JpaRepository<FeeConfigurationEntity, Long> {
    Optional<FeeConfigurationEntity> findByFeeTypeAndActiveTrue(String feeType);
}
