package com.riseup.wallet.scheduler;

import com.riseup.wallet.entity.Wallet;
import com.riseup.wallet.repository.WalletRepository;
import com.riseup.wallet.dto.WalletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class CacheWarmScheduler {

    private final WalletRepository walletRepository;
    private final CacheManager cacheManager;

    public CacheWarmScheduler(WalletRepository walletRepository, CacheManager cacheManager) {
        this.walletRepository = walletRepository;
        this.cacheManager = cacheManager;
    }

    // Warm cache on startup and every 6 hours
    @Scheduled(initialDelay = 10000, fixedDelay = 21600000)
    public void warmActiveWalletsCache() {
        log.info("CacheWarmScheduler: Warming wallets cache...");
        List<Wallet> wallets = walletRepository.findAll();
        Cache walletCache = cacheManager.getCache("wallet");

        if (walletCache == null) {
            return;
        }

        int count = 0;
        for (Wallet w : wallets) {
            try {
                WalletResponse response = new WalletResponse(w.getAvailableBalance(), w.getBlockedBalance());
                walletCache.put(w.getUser().getId(), response);
                count++;
            } catch (Exception e) {
                log.error("CacheWarmScheduler: Failed to warm cache for user {}", w.getUser().getId(), e);
            }
        }
        log.info("CacheWarmScheduler: Successfully warmed cache for {} wallets.", count);
    }
}
