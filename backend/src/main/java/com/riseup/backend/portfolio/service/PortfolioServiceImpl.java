package com.riseup.backend.portfolio.service;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.auth.repository.UserRepository;
import com.riseup.backend.core.exception.ResourceConflictException;
import com.riseup.backend.core.exception.ResourceNotFoundException;
import com.riseup.backend.marketdata.domain.Stock;
import com.riseup.backend.marketdata.repository.StockRepository;
import com.riseup.backend.portfolio.domain.Holding;
import com.riseup.backend.portfolio.dto.response.HoldingResponse;
import com.riseup.backend.portfolio.dto.response.PortfolioSummaryResponse;
import com.riseup.backend.portfolio.repository.HoldingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PortfolioServiceImpl implements PortfolioService {

    private final UserRepository userRepository;
    private final StockRepository stockRepository;
    private final HoldingRepository holdingRepository;

    public PortfolioServiceImpl(
            UserRepository userRepository,
            StockRepository stockRepository,
            HoldingRepository holdingRepository) {
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.holdingRepository = holdingRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HoldingResponse> getPortfolio(UUID userId, Pageable pageable) {
        // Validate user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        Page<Holding> holdings = holdingRepository.findByUser_Id(userId, pageable);
        return holdings.map(this::mapToHoldingResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public HoldingResponse getHolding(UUID userId, String symbol) {
        // Validate user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));
        Holding holding = holdingRepository.findByUser_IdAndStock_Id(userId, stock.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Holding not found for symbol: " + symbol));
        return mapToHoldingResponse(holding);
    }

    @Override
    @Transactional(readOnly = true)
    public PortfolioSummaryResponse getSummary(UUID userId) {
        // Validate user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }

        List<Holding> holdings = holdingRepository.findByUser_Id(userId);

        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal totalCurrentValue = BigDecimal.ZERO;

        for (Holding holding : holdings) {
            totalInvested = totalInvested.add(holding.getInvestedValue());
            BigDecimal currentValue = holding.getStock().getCurrentPrice()
                    .multiply(BigDecimal.valueOf(holding.getQuantity()));
            totalCurrentValue = totalCurrentValue.add(currentValue);
        }

        BigDecimal totalPnL = totalCurrentValue.subtract(totalInvested);
        BigDecimal pnlPercentage = BigDecimal.ZERO;
        if (totalInvested.compareTo(BigDecimal.ZERO) > 0) {
            pnlPercentage = totalPnL.divide(totalInvested, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        return new PortfolioSummaryResponse(
                totalInvested,
                totalCurrentValue,
                totalPnL,
                pnlPercentage,
                (long) holdings.size()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public long getHoldingCount(UUID userId) {
        // Validate user exists
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        return holdingRepository.countByUser_Id(userId);
    }

    @Override
    public void addHolding(UUID userId, String symbol, int quantity, BigDecimal buyPrice) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        if (buyPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));

        Holding holding = holdingRepository.findByUser_IdAndStock_Id(userId, stock.getId())
                .orElse(null);

        if (holding == null) {
            BigDecimal investedValue = buyPrice.multiply(BigDecimal.valueOf(quantity));
            holding = Holding.builder()
                    .user(user)
                    .stock(stock)
                    .quantity(quantity)
                    .averagePrice(buyPrice)
                    .investedValue(investedValue)
                    .build();
        } else {
            int newQuantity = holding.getQuantity() + quantity;
            BigDecimal additionalCost = buyPrice.multiply(BigDecimal.valueOf(quantity));
            BigDecimal newInvestedValue = holding.getInvestedValue().add(additionalCost);
            BigDecimal newAveragePrice = newInvestedValue.divide(BigDecimal.valueOf(newQuantity), 4, RoundingMode.HALF_UP);

            holding.setQuantity(newQuantity);
            holding.setInvestedValue(newInvestedValue);
            holding.setAveragePrice(newAveragePrice);
        }

        holdingRepository.save(holding);
    }

    @Override
    public void removeHolding(UUID userId, String symbol, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Stock stock = stockRepository.findBySymbol(symbol)
                .orElseThrow(() -> new ResourceNotFoundException("Stock not found"));

        Holding holding = holdingRepository.findByUser_IdAndStock_Id(userId, stock.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Holding not found for symbol: " + symbol));

        if (holding.getQuantity() < quantity) {
            throw new ResourceConflictException("Cannot sell more shares than currently held");
        }

        int newQuantity = holding.getQuantity() - quantity;
        if (newQuantity == 0) {
            holdingRepository.delete(holding);
        } else {
            holding.setQuantity(newQuantity);
            BigDecimal newInvestedValue = holding.getAveragePrice().multiply(BigDecimal.valueOf(newQuantity));
            holding.setInvestedValue(newInvestedValue);
            holdingRepository.save(holding);
        }
    }

    private HoldingResponse mapToHoldingResponse(Holding holding) {
        Stock stock = holding.getStock();
        int quantity = holding.getQuantity();
        BigDecimal currentPrice = stock.getCurrentPrice();
        BigDecimal currentValue = currentPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal investedValue = holding.getInvestedValue();
        BigDecimal unrealizedPnL = currentValue.subtract(investedValue);

        BigDecimal pnlPercentage = BigDecimal.ZERO;
        if (investedValue.compareTo(BigDecimal.ZERO) > 0) {
            pnlPercentage = unrealizedPnL.divide(investedValue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        return new HoldingResponse(
                stock.getSymbol(),
                stock.getCompanyName(),
                quantity,
                holding.getAveragePrice(),
                investedValue,
                currentPrice,
                currentValue,
                unrealizedPnL,
                pnlPercentage
        );
    }
}
