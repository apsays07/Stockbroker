package com.riseup.market.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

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
    @Builder.Default
    private BigDecimal previousClose = BigDecimal.ZERO;

    @Column(name = "day_high", nullable = false, precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal dayHigh = BigDecimal.ZERO;

    @Column(name = "day_low", nullable = false, precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal dayLow = BigDecimal.ZERO;

    @Column(name = "volume", nullable = false)
    @Builder.Default
    private Long volume = 0L;

    @Enumerated(EnumType.STRING)
    @Column(name = "market_status", nullable = false, length = 20)
    @Builder.Default
    private MarketStatus marketStatus = MarketStatus.OPEN;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
}
