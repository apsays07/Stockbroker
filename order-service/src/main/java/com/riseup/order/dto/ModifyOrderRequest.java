package com.riseup.order.dto;

import com.riseup.order.entity.ProductType;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

public record ModifyOrderRequest(
    @Min(value = 1, message = "Quantity must be greater than zero")
    Integer quantity,
    
    BigDecimal limitPrice,
    
    ProductType productType
) {}
