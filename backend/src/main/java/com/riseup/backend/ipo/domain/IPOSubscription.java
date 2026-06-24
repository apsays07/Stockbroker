package com.riseup.backend.ipo.domain;

import com.riseup.backend.auth.domain.User;
import com.riseup.backend.core.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "ipo_subscriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IPOSubscription extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ipo_id", nullable = false)
    private IPO ipo;

    @Builder.Default
    @Column(name = "shares_bid", nullable = false)
    private Integer sharesBid = 0;

    @Builder.Default
    @Column(name = "price_bid", nullable = false, precision = 15, scale = 2)
    private BigDecimal priceBid = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "lots", nullable = false)
    private Integer lots = 1;

    @Builder.Default
    @Column(name = "application_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal applicationAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "allotted", nullable = false)
    private Boolean allotted = false;
}
