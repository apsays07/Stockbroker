package com.riseup.backend.ipo.domain;

import com.riseup.backend.core.constants.enums.IPOStatus;
import com.riseup.backend.core.domain.BaseEntity;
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
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ipos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IPO extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "symbol", unique = true, nullable = false)
    private String symbol;

    @Column(name = "price_band_lower", nullable = false, precision = 15, scale = 2)
    private BigDecimal priceBandLower;

    @Column(name = "price_band_upper", nullable = false, precision = 15, scale = 2)
    private BigDecimal priceBandUpper;

    @Column(name = "issue_price", precision = 15, scale = 2)
    private BigDecimal issuePrice;

    @Builder.Default
    @Column(name = "lot_size", nullable = false)
    private Integer lotSize = 1;

    @Column(name = "issue_size")
    private Long issueSize;

    @Column(name = "open_date")
    private Instant openDate;

    @Column(name = "close_date")
    private Instant closeDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "ipo_status")
    private IPOStatus ipoStatus;

    @Builder.Default
    @OneToMany(mappedBy = "ipo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<IPOSubscription> subscriptions = new ArrayList<>();
}
