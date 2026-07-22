package com.riseup.backend.admin.service;

import com.riseup.backend.admin.dto.AdminWalletResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

public interface AdminWalletService {
    @PreAuthorize("hasRole('ADMIN')")
    Page<AdminWalletResponse> getWalletsOverview(Pageable pageable);
}
