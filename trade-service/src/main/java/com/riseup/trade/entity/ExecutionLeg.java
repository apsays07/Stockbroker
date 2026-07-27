package com.riseup.trade.entity;

import com.riseup.trade.entity.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "execution_legs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionLeg {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trade_match_id", nullable = false)
    private TradeMatch tradeMatch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_snapshot_id", nullable = false)
    private OrderSnapshot orderSnapshot;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "side", nullable = false, length = 10)
    private TransactionType side;

    @Column(name = "filled_quantity", nullable = false)
    private int filledQuantity;

    @Column(name = "filled_price", nullable = false, precision = 19, scale = 4)
    private BigDecimal filledPrice;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
