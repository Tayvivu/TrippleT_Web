package com.triplet.shop.dto;

import com.triplet.shop.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ReportSummary(
        LocalDate from,
        LocalDate to,
        BigDecimal completedRevenue,
        long totalOrders,
        long completedOrders,
        BigDecimal averageOrderValue,
        Map<OrderStatus, Long> countsByStatus,
        List<TopProductRow> topSellingProducts
) {
    public record TopProductRow(String productName, long quantitySold, BigDecimal revenue) {}
}
