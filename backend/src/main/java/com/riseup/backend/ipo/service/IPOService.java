package com.riseup.backend.ipo.service;

import com.riseup.backend.ipo.domain.IPO;
import com.riseup.backend.ipo.domain.IPOSubscription;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface IPOService {
    List<IPO> getActiveIPOs();
    IPOSubscription subscribeToIPO(UUID userId, UUID ipoId, int shares, BigDecimal price);
    List<IPOSubscription> getUserSubscriptions(UUID userId);
}
