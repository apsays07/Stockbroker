package com.riseup.trade.service;

import com.riseup.trade.entity.OrderSnapshot;
import com.riseup.trade.entity.enums.OrderBookStatus;
import com.riseup.trade.entity.enums.OrderType;
import com.riseup.trade.exception.TradeExecutionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Validates orders before they enter the matching engine.
 */
@Component
@Slf4j
public class ExecutionValidator {

    public void validateOrderForBook(OrderSnapshot snapshot) {
        if (snapshot.getQuantity() <= 0) {
            throw new TradeExecutionException("Order quantity must be positive: ref=" + snapshot.getOrderReference());
        }
        if (snapshot.getOrderType() == OrderType.LIMIT && snapshot.getLimitPrice() == null) {
            throw new TradeExecutionException("Limit orders require a limit price: ref=" + snapshot.getOrderReference());
        }
        if (snapshot.getBookStatus() != OrderBookStatus.OPEN) {
            throw new TradeExecutionException("Order is not in OPEN status: ref=" + snapshot.getOrderReference());
        }
    }
}
