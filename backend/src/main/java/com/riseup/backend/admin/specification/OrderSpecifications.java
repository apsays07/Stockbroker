package com.riseup.backend.admin.specification;

import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.core.constants.enums.OrderStatus;
import com.riseup.backend.core.constants.enums.TransactionType;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class OrderSpecifications {

    private OrderSpecifications() {}

    public static Specification<Order> filterOrders(
            String status, 
            String symbol, 
            String transactionType, 
            Instant startDate, 
            Instant endDate) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null && !status.trim().isEmpty()) {
                try {
                    OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
                    predicates.add(cb.equal(root.get("status"), orderStatus));
                } catch (IllegalArgumentException e) {
                    // Ignore invalid status enum parameter
                }
            }

            if (symbol != null && !symbol.trim().isEmpty()) {
                predicates.add(cb.equal(cb.lower(root.join("stock").get("symbol")), symbol.toLowerCase()));
            }

            if (transactionType != null && !transactionType.trim().isEmpty()) {
                try {
                    TransactionType txType = TransactionType.valueOf(transactionType.toUpperCase());
                    predicates.add(cb.equal(root.get("transactionType"), txType));
                } catch (IllegalArgumentException e) {
                    // Ignore invalid enum parameter
                }
            }

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDate));
            }

            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
