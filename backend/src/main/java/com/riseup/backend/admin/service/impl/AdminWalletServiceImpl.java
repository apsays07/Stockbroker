package com.riseup.backend.admin.service.impl;

import com.riseup.backend.admin.dto.AdminWalletResponse;
import com.riseup.backend.admin.service.AdminWalletService;
import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.wallet.domain.Wallet;
import com.riseup.backend.wallet.repository.WalletRepository;
import com.riseup.backend.wallet.repository.WalletTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class AdminWalletServiceImpl implements AdminWalletService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository walletTransactionRepository;

    public AdminWalletServiceImpl(
            UserRepository userRepository,
            WalletRepository walletRepository,
            WalletTransactionRepository walletTransactionRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.walletTransactionRepository = walletTransactionRepository;
    }

    @Override
    public Page<AdminWalletResponse> getWalletsOverview(Pageable pageable) {
        return userRepository.findAll(pageable).map(user -> {
            Wallet wallet = walletRepository.findByUserId(user.getId()).orElse(null);
            BigDecimal balance = BigDecimal.ZERO;
            BigDecimal totalDeposits = BigDecimal.ZERO;
            BigDecimal totalWithdrawals = BigDecimal.ZERO;

            if (wallet != null) {
                balance = wallet.getAvailableBalance().add(wallet.getBlockedBalance());
                totalDeposits = walletTransactionRepository.sumDepositsByWalletId(wallet.getId());
                totalWithdrawals = walletTransactionRepository.sumWithdrawalsByWalletId(wallet.getId());
            }

            return new AdminWalletResponse(
                    user.getId(),
                    user.getEmail(),
                    balance,
                    totalDeposits,
                    totalWithdrawals
            );
        });
    }
}
