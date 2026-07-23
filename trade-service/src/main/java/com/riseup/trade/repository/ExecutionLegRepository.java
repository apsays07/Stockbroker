package com.riseup.trade.repository;

import com.riseup.trade.entity.ExecutionLeg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExecutionLegRepository extends JpaRepository<ExecutionLeg, Long> {
    List<ExecutionLeg> findByTradeMatchId(Long tradeMatchId);
    List<ExecutionLeg> findByUserId(UUID userId);
    List<ExecutionLeg> findByOrderSnapshotId(Long orderSnapshotId);
}
