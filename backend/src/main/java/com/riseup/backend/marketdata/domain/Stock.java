package com.riseup.backend.marketdata.domain;

import com.riseup.backend.core.constants.enums.MarketStatus;
import com.riseup.backend.core.domain.BaseEntity;
import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.portfolio.domain.Holding;
import com.riseup.backend.watchlist.domain.Watchlist;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "stocks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Stock extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @Column(name = "symbol", nullable = false, unique = true, length = 20)
    private String symbol;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "sector")
    private String sector;

    @Column(name = "exchange", nullable = false)
    private String exchange;

    @Column(name = "market_cap", precision = 20, scale = 2)
    private BigDecimal marketCap;

    @Column(name = "current_price", nullable = false, precision = 15, scale = 4)
    private BigDecimal currentPrice;

    @Column(name = "pe_ratio", precision = 10, scale = 2)
    private BigDecimal peRatio;

    @Column(name = "week_52_high", precision = 15, scale = 4)
    private BigDecimal week52High;

    @Column(name = "week_52_low", precision = 15, scale = 4)
    private BigDecimal week52Low;

    @Column(name = "previous_close", nullable = false, precision = 15, scale = 4)
    private BigDecimal previousClose;

    @Column(name = "day_high", nullable = false, precision = 15, scale = 4)
    private BigDecimal dayHigh;

    @Column(name = "day_low", nullable = false, precision = 15, scale = 4)
    private BigDecimal dayLow;

    @Column(name = "volume", nullable = false)
    private Long volume;

    @Enumerated(EnumType.STRING)
    @Column(name = "market_status", nullable = false, length = 20)
    @Builder.Default
    private MarketStatus marketStatus = MarketStatus.OPEN;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Builder.Default
    @OneToMany(mappedBy = "stock", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Watchlist> watchlists = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "stock", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Holding> holdings = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "stock", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Order> orders = new ArrayList<>();
}
