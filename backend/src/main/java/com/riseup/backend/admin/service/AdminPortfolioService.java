package com.riseup.backend.admin.service;

import com.riseup.backend.admin.dto.AdminPortfolioResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

public interface AdminPortfolioService {
    @PreAuthorize("hasRole('ADMIN')")
    Page<AdminPortfolioResponse> getPortfoliosOverview(Pageable pageable);
}
