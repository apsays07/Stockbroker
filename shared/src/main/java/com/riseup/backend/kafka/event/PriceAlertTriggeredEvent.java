package com.riseup.backend.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PriceAlertTriggeredEvent extends BaseEvent {
    private String alertId;
    private String symbol;
    private BigDecimal targetPrice;
    private BigDecimal currentPrice;
    private String condition;
}
