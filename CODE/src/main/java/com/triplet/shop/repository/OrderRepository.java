package com.triplet.shop.repository;

import com.triplet.shop.entity.Order;
import com.triplet.shop.entity.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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

    @EntityGraph(attributePaths = {"user"})
    List<Order> findTop10ByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"user"})
    @Query("""
            select o from Order o
            where (:keyword = '' or lower(o.reference) like lower(concat('%', :keyword, '%'))
                   or lower(o.customerName) like lower(concat('%', :keyword, '%'))
                   or lower(o.email) like lower(concat('%', :keyword, '%')))
              and (:status is null or o.status = :status)
            order by o.createdAt desc
            """)
    List<Order> searchAdmin(@Param("keyword") String keyword, @Param("status") OrderStatus status);

    List<Order> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findByIdForUpdate(@Param("id") Long id);

    @Query("select coalesce(sum(o.total), 0) from Order o where o.status = com.triplet.shop.entity.OrderStatus.COMPLETED")
    BigDecimal sumCompletedRevenue();

    @Query("select o.user.id, count(o) from Order o where o.user is not null group by o.user.id")
    List<Object[]> countOrdersByUser();

    long countByStatus(OrderStatus status);
}
