package com.triplet.shop.repository;

import com.triplet.shop.entity.Order;
import com.triplet.shop.entity.OrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"items", "user"})
    Optional<Order> findByReference(String reference);

    @EntityGraph(attributePaths = {"items", "user"})
    Optional<Order> findWithItemsById(Long id);

    @EntityGraph(attributePaths = {"items"})
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"user"})
    List<Order> findAllByOrderByCreatedAtDesc();

    @Query("select coalesce(sum(o.total), 0) from Order o where o.status <> com.triplet.shop.entity.OrderStatus.CANCELLED")
    BigDecimal sumCompletedOrActiveSales();

    long countByStatus(OrderStatus status);
}
