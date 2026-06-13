package ru.kpfu.itis.sorokin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.kpfu.itis.sorokin.entity.Order;
import ru.kpfu.itis.sorokin.entity.OrderStatus;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    @Query("""
        SELECT o
        FROM Order o JOIN FETCH o.orderItems
        WHERE o.id = :id
    """)
    Optional<Order> findByIdWithItems(@Param("id") UUID id);

    @Query(
        value = """
            SELECT COALESCE(SUM(oi.quantity * oi.price), 0)
            FROM orders o
            JOIN order_item oi ON o.id = oi.order_id
            WHERE customer_name = :customerName
            """,
        nativeQuery = true
    )
    BigDecimal totalAmountByCustomerName(@Param("customerName") String customerName);
}
