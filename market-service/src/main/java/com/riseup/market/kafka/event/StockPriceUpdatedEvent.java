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
public class StockPriceUpdatedEvent extends BaseEvent {
    private String symbol;
    private BigDecimal currentPrice;
    private BigDecimal previousClose;
    private BigDecimal dayHigh;
    private BigDecimal dayLow;
    private Long volume;
    private String marketStatus;
    private Long entityVersion; // entity version for LWW
    
    @Builder.Default
    private int version = 1;
}
