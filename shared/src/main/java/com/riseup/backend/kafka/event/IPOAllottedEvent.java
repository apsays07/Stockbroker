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
public class IPOAllottedEvent extends BaseEvent {
    private String ipoApplicationId;
    private String symbol;
    private Integer sharesAllotted;
    private BigDecimal pricePerShare;
    private BigDecimal totalAmount;
}
