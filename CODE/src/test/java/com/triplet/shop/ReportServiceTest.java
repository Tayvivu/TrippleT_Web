package com.triplet.shop;

import com.triplet.shop.dto.ReportSummary;
import com.triplet.shop.entity.Order;
import com.triplet.shop.entity.OrderStatus;
import com.triplet.shop.repository.OrderItemRepository;
import com.triplet.shop.repository.OrderRepository;
import com.triplet.shop.service.ReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OrderItemRepository orderItemRepository;

    @Test
    void generateUsesDateRangeAndSqlTopSellingAggregation() {
        ReportService reportService = new ReportService(orderRepository, orderItemRepository);

        Order completed1 = new Order();
        completed1.setStatus(OrderStatus.COMPLETED);
        completed1.setTotal(new BigDecimal("300000"));

        Order completed2 = new Order();
        completed2.setStatus(OrderStatus.COMPLETED);
        completed2.setTotal(new BigDecimal("500000"));

        Order cancelled = new Order();
        cancelled.setStatus(OrderStatus.CANCELLED);
        cancelled.setTotal(new BigDecimal("200000"));

        when(orderRepository.findByCreatedAtBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(completed1, completed2, cancelled));
        when(orderItemRepository.findTopSellingCompletedProducts(
                any(LocalDateTime.class), any(LocalDateTime.class), eq(PageRequest.of(0, 10))))
                .thenReturn(List.of(
                        new Object[]{"Áo thun basic trắng", 5L, new BigDecimal("795000")},
                        new Object[]{"Hoodie nỉ chân cua xám tiêu", 2L, new BigDecimal("778000")}
                ));

        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 12);
        ReportSummary summary = reportService.generate(from, to);

        assertEquals(from, summary.from());
        assertEquals(to, summary.to());
        assertEquals(new BigDecimal("800000"), summary.completedRevenue());
        assertEquals(3L, summary.totalOrders());
        assertEquals(2L, summary.completedOrders());
        assertEquals(new BigDecimal("400000"), summary.averageOrderValue());
        assertEquals(2L, summary.countsByStatus().get(OrderStatus.COMPLETED));
        assertEquals(1L, summary.countsByStatus().get(OrderStatus.CANCELLED));
        assertEquals(0L, summary.countsByStatus().get(OrderStatus.PENDING));
        assertEquals(2, summary.topSellingProducts().size());
        assertEquals("Áo thun basic trắng", summary.topSellingProducts().get(0).productName());
        assertEquals(5L, summary.topSellingProducts().get(0).quantitySold());
        assertEquals(new BigDecimal("795000"), summary.topSellingProducts().get(0).revenue());

        verify(orderRepository).findByCreatedAtBetween(any(LocalDateTime.class), any(LocalDateTime.class));
        verify(orderItemRepository).findTopSellingCompletedProducts(
                any(LocalDateTime.class), any(LocalDateTime.class), eq(PageRequest.of(0, 10)));
    }
}
