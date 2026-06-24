package com.riseup.backend.marketdata.repository;

import com.riseup.backend.marketdata.domain.Stock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findBySymbol(String symbol);

    boolean existsBySymbol(String symbol);

    List<Stock> findByIsActiveTrue();

    List<Stock> findByCompanyNameContainingIgnoreCase(String keyword);

    Page<Stock> findByCompanyNameContainingIgnoreCase(String keyword, Pageable pageable);

    Page<Stock> findBySymbolContainingIgnoreCaseOrCompanyNameContainingIgnoreCase(String symbol, String companyName, Pageable pageable);

    Page<Stock> findAll(Pageable pageable);

    @Query("SELECT DISTINCT s.sector FROM Stock s WHERE s.sector IS NOT NULL AND s.isActive = true")
    List<String> findDistinctSectors();
}
