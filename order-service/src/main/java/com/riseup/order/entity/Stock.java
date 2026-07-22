package com.riseup.order.entity;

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
public class Stock {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @Column(name = "symbol", nullable = false, unique = true, length = 20)
    private String symbol;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "current_price", nullable = false, precision = 15, scale = 4)
    private BigDecimal currentPrice;

    @Column(name = "day_high", nullable = false, precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal dayHigh = BigDecimal.ZERO;

    @Column(name = "day_low", nullable = false, precision = 15, scale = 4)
    @Builder.Default
    private BigDecimal dayLow = BigDecimal.ZERO;

    @Column(name = "volume", nullable = false)
    @Builder.Default
    private Long volume = 0L;

    @Column(name = "market_status", nullable = false, length = 20)
    @Builder.Default
    private String marketStatus = "OPEN";

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean isActive = true;

    @Version
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Long version = 0L;
}
