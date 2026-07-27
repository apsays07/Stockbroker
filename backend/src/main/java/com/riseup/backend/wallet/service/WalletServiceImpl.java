package com.riseup.backend.wallet.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.exception.ResourceConflictException;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.security.jwt.JwtTokenProvider;
import com.riseup.backend.wallet.dto.request.DepositRequest;
import com.riseup.backend.wallet.dto.request.WithdrawRequest;
import com.riseup.backend.wallet.dto.response.WalletResponse;
import com.riseup.backend.wallet.dto.response.WalletTransactionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class WalletServiceImpl implements WalletService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final RestClient restClient;

    public WalletServiceImpl(
            UserRepository userRepository,
            JwtTokenProvider jwtTokenProvider,
            @Value("${app.wallet-service.url:http://localhost:5033}") String walletServiceUrl) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.restClient = RestClient.builder().baseUrl(walletServiceUrl).build();
    }

    private String getJwtToken(UUID userId) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            return jwtTokenProvider.generateAccessToken(userDetails.getUsername());
        }
        // Fallback: Generate a system JWT on the fly
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return jwtTokenProvider.generateAccessToken(user.getEmail());
    }

    @Override
    public WalletResponse getWallet(UUID userId) {
        String token = getJwtToken(userId);
        return restClient.get()
                .uri("/api/v1/wallets")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, resp) -> {
                    throw new ResourceNotFoundException("Wallet not found");
                })
                .body(WalletResponse.class);
    }

    @Override
    public WalletResponse deposit(UUID userId, DepositRequest request) {
        String token = getJwtToken(userId);
        return restClient.post()
                .uri("/api/v1/wallets/deposit")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .onStatus(status -> status.value() == 409, (req, resp) -> {
                    throw new ResourceConflictException("Idempotency/funds conflict");
                })
                .body(WalletResponse.class);
    }

    @Override
    public WalletResponse withdraw(UUID userId, WithdrawRequest request) {
        String token = getJwtToken(userId);
        return restClient.post()
                .uri("/api/v1/wallets/withdraw")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .onStatus(status -> status.value() == 409, (req, resp) -> {
                    throw new ResourceConflictException("Insufficient funds / conflict");
                })
                .body(WalletResponse.class);
    }

    @Override
    public Page<WalletTransactionResponse> getTransactions(UUID userId, Pageable pageable) {
        String token = getJwtToken(userId);
        // Page requests over REST can be simplified or mapped
        try {
            Map<String, Object> pageResult = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/wallets/transactions")
                            .queryParam("page", pageable.getPageNumber())
                            .queryParam("size", pageable.getPageSize())
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            if (pageResult == null || !pageResult.containsKey("content")) {
                return Page.empty();
            }

            List<Map<String, Object>> contentList = (List<Map<String, Object>>) pageResult.get("content");
            List<WalletTransactionResponse> mappedContent = contentList.stream()
                    .map(m -> new WalletTransactionResponse(
                            (String) m.get("transactionType"),
                            new BigDecimal(m.get("amount").toString()),
                            (String) m.get("referenceId"),
                            (String) m.get("remarks"),
                            null // Date mapping can be parsed if needed
                    )).toList();

            return new PageImpl<>(mappedContent, pageable, mappedContent.size());
        } catch (Exception ex) {
            log.error("Failed to query transaction history", ex);
            return Page.empty();
        }
    }

    @Override
    public void reserveFunds(UUID userId, BigDecimal amount, String orderReference) {
        String token = getJwtToken(userId);
        Map<String, Object> body = Map.of(
                "amount", amount,
                "orderReference", orderReference
        );
        restClient.post()
                .uri("/api/v1/wallets/reserve")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void releaseFunds(UUID userId, BigDecimal amount, String orderReference) {
        String token = getJwtToken(userId);
        Map<String, Object> body = Map.of(
                "amount", amount,
                "orderReference", orderReference
        );
        restClient.post()
                .uri("/api/v1/wallets/release")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void commitReservedFunds(UUID userId, BigDecimal amount, String orderReference) {
        String token = getJwtToken(userId);
        Map<String, Object> body = Map.of(
                "amount", amount,
                "orderReference", orderReference
        );
        restClient.post()
                .uri("/api/v1/wallets/confirm")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }
}
