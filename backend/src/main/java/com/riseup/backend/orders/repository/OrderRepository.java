package com.riseup.backend.orders.repository;

import com.riseup.backend.orders.domain.Order;
import com.riseup.backend.core.constants.enums.OrderStatus;
import com.riseup.backend.core.constants.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
    Page<Order> findByUser_IdOrderByCreatedAtDesc(UUID userId, Pageable pageable);
    Page<Order> findByUser_IdAndStatusOrderByCreatedAtDesc(UUID userId, OrderStatus status, Pageable pageable);
    Optional<Order> findByOrderReference(String orderReference);
    Optional<Order> findByOrderReferenceAndUser_Id(String orderReference, UUID userId);
    long countByUser_Id(UUID userId);
    long countByUser_IdAndStatus(UUID userId, OrderStatus status);
    long countByStatus(OrderStatus status);
    long countByStatusAndCreatedAtAfter(OrderStatus status, Instant time);
    long countByCreatedAtAfter(Instant time);
    
    // Keyset pagination for scheduler batching
    @Query("SELECT o FROM Order o JOIN FETCH o.stock WHERE o.status = :status AND o.id > :lastId ORDER BY o.id ASC")
    List<Order> findByStatusAndIdGreaterThanOrderByIdAsc(
            @Param("status") OrderStatus status, 
            @Param("lastId") Long lastId, 
            Pageable pageable
    );

    @Query("SELECT COALESCE(SUM(o.quantity - o.filledQuantity), 0) FROM Order o " +
           "WHERE o.user.id = :userId AND o.stock.id = :stockId " +
           "AND o.transactionType = :txType AND o.status = 'PENDING'")
    int getPendingQuantitySum(
            @Param("userId") UUID userId, 
            @Param("stockId") Long stockId, 
            @Param("txType") TransactionType txType
    );
}
