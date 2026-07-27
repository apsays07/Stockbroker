package com.riseup.backend.admin.service;

import com.riseup.backend.admin.dto.AdminDashboardResponse;
import org.springframework.security.access.prepost.PreAuthorize;

public interface AdminDashboardService {
    @PreAuthorize("hasRole('ADMIN')")
    AdminDashboardResponse getDashboardSummary();
}
