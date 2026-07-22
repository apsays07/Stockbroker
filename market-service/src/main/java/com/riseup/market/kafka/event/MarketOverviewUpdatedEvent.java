package com.riseup.market.kafka.event;

import com.riseup.backend.kafka.event.BaseEvent;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class MarketOverviewUpdatedEvent extends BaseEvent {
    private String marketStatus;
    private long totalStocks;
    private long gainers;
    private long losers;
    private long unchanged;
    private BigDecimal totalMarketCap;
    
    @Builder.Default
    private int version = 1;
}
