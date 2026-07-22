package com.riseup.backend.admin.service;

import com.riseup.backend.admin.dto.AdminTradingAnalyticsResponse;
import com.riseup.backend.admin.dto.AdminUserAnalyticsResponse;
import org.springframework.security.access.prepost.PreAuthorize;

public interface AdminAnalyticsService {

    @PreAuthorize("hasRole('ADMIN')")
    AdminTradingAnalyticsResponse getTradingStatistics();

    @PreAuthorize("hasRole('ADMIN')")
    AdminUserAnalyticsResponse getUserStatistics();
}
