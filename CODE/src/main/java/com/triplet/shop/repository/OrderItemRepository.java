package com.triplet.shop.repository;

import com.triplet.shop.entity.OrderItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    boolean existsByProductId(Long productId);

    @Query("""
            select i.productName, sum(i.quantity), sum(i.lineTotal)
            from OrderItem i
            join i.order o
            where o.status = com.triplet.shop.entity.OrderStatus.COMPLETED
              and o.createdAt >= :start
              and o.createdAt <= :end
            group by i.productName
            order by sum(i.quantity) desc, sum(i.lineTotal) desc
            """)
    List<Object[]> findTopSellingCompletedProducts(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            Pageable pageable);
}
