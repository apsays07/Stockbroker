package com.riseup.trade.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "trade_matches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trade_execution_id", nullable = false)
    private TradeExecution tradeExecution;

    @Column(name = "buy_leg_id")
    private Long buyLegId;

    @Column(name = "sell_leg_id")
    private Long sellLegId;

    @Column(name = "matched_quantity", nullable = false)
    private int matchedQuantity;

    @Column(name = "matched_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal matchedPrice;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
