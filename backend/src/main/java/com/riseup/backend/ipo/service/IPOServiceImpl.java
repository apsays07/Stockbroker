package com.riseup.backend.ipo.service;

import com.riseup.backend.ipo.domain.IPO;
import com.riseup.backend.ipo.domain.IPOSubscription;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class IPOServiceImpl implements IPOService {

    @Override
    public List<IPO> getActiveIPOs() {
        return Collections.emptyList();
    }

    @Override
    public IPOSubscription subscribeToIPO(UUID userId, UUID ipoId, int shares, BigDecimal price) {
        return null;
    }

    @Override
    public List<IPOSubscription> getUserSubscriptions(UUID userId) {
        return Collections.emptyList();
    }
}
