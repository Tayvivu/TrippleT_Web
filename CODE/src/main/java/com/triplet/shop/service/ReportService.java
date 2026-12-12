package com.triplet.shop.service;

import com.triplet.shop.dto.ReportSummary;
import com.triplet.shop.entity.Order;
import com.triplet.shop.entity.OrderStatus;
import com.triplet.shop.repository.OrderItemRepository;
import com.triplet.shop.repository.OrderRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    public ReportService(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    public ReportSummary generate(LocalDate from, LocalDate to) {
        LocalDate end = (to != null) ? to : LocalDate.now();
        LocalDate start = (from != null) ? from : end.minusDays(29);
        if (start.isAfter(end)) {
            LocalDate tmp = start;
            start = end;
            end = tmp;
        }

        LocalDateTime startTime = start.atStartOfDay();
        LocalDateTime endTime = end.atTime(23, 59, 59, 999_999_000);
        List<Order> orders = orderRepository.findByCreatedAtBetween(startTime, endTime);

        Map<OrderStatus, Long> countsByStatus = new EnumMap<>(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            countsByStatus.put(status, 0L);
        }

        BigDecimal completedRevenue = BigDecimal.ZERO;
        long completedOrders = 0L;

        for (Order order : orders) {
            countsByStatus.merge(order.getStatus(), 1L, Long::sum);
            if (order.getStatus() == OrderStatus.COMPLETED) {
                completedOrders++;
                if (order.getTotal() != null) {
                    completedRevenue = completedRevenue.add(order.getTotal());
                }
            }
        }

        BigDecimal aov = completedOrders > 0
                ? completedRevenue.divide(BigDecimal.valueOf(completedOrders), 0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        List<ReportSummary.TopProductRow> topProducts = orderItemRepository
                .findTopSellingCompletedProducts(startTime, endTime, PageRequest.of(0, 10))
                .stream()
                .map(row -> new ReportSummary.TopProductRow(
                        String.valueOf(row[0]),
                        row[1] instanceof Number n ? n.longValue() : 0L,
                        row[2] instanceof BigDecimal bd ? bd : BigDecimal.ZERO
                ))
                .toList();

        return new ReportSummary(
                start,
                end,
                completedRevenue,
                orders.size(),
                completedOrders,
                aov,
                countsByStatus,
                topProducts
        );
    }
}
