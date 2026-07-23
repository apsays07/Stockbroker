package com.riseup.trade.entity;

import com.riseup.trade.entity.enums.OrderBookStatus;
import com.riseup.trade.entity.enums.OrderType;
import com.riseup.trade.entity.enums.TransactionType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_snapshots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderSnapshot extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "order_reference", nullable = false, unique = true, length = 100)
    private String orderReference;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "symbol", nullable = false, length = 20)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_type", nullable = false, length = 20)
    private OrderType orderType;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 10)
    private TransactionType transactionType;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Column(name = "limit_price", precision = 19, scale = 4)
    private BigDecimal limitPrice;

    @Column(name = "total_amount", precision = 19, scale = 4)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "book_status", nullable = false, length = 30)
    @Builder.Default
    private OrderBookStatus bookStatus = OrderBookStatus.OPEN;

    @Column(name = "remaining_quantity", nullable = false)
    private int remainingQuantity;

    /** Server-generated timestamp used for FIFO ordering. Client timestamps are ignored. */
    @Column(name = "server_timestamp", nullable = false)
    @Builder.Default
    private Instant serverTimestamp = Instant.now();

    @Version
    @Column(name = "version", nullable = false)
    @Builder.Default
    private Long version = 0L;
}
