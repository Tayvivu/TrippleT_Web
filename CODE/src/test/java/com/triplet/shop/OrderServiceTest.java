package com.triplet.shop;

import com.triplet.shop.entity.*;
import com.triplet.shop.repository.CouponRepository;
import com.triplet.shop.repository.OrderRepository;
import com.triplet.shop.repository.ProductRepository;
import com.triplet.shop.service.CartService;
import com.triplet.shop.service.CouponService;
import com.triplet.shop.service.OrderService;
import com.triplet.shop.service.PricingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private ProductRepository productRepository;
    @Mock private CouponRepository couponRepository;

    private OrderService orderService;
    private CartService cart;

    @BeforeEach
    void setUp() {
        CouponService couponService = new CouponService(couponRepository);
        orderService = new OrderService(orderRepository, productRepository,
                new PricingService(), couponService, new BigDecimal("30000"));
        cart = new CartService();
    }

    private Product sampleProduct(Long id, int stock) {
        Product p = new Product();
        p.setId(id);
        p.setName("Áo thun basic trắng");
        p.setSlug("ao-thun-basic-trang");
        p.setGuestPrice(new BigDecimal("159000"));
        p.setMemberPrice(new BigDecimal("139000"));
        p.setStock(stock);
        p.setSizes("S,M,L,XL");
        p.setStatus(ProductStatus.ACTIVE);
        return p;
    }

    @Test
    void guestCheckoutUsesGuestPriceDecrementsStockAndClearsCart() {
        Product p = sampleProduct(1L, 10);
        cart.add(1L, "M", 2);
        cart.add(1L, "L", 1);

        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(p));
        when(orderRepository.findByReference(anyString())).thenReturn(Optional.empty());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = orderService.placeOrder(
                null, "Khách Hàng", "guest@test.com", "0909111222", "Q5 TP.HCM", cart);

        assertNull(order.getUser());
        assertTrue(order.getReference().startsWith("TT-"));
        assertEquals(new BigDecimal("477000"), order.getSubtotal());
        assertEquals(BigDecimal.ZERO, order.getDiscount());
        assertEquals(new BigDecimal("30000"), order.getDeliveryFee());
        assertEquals(new BigDecimal("507000"), order.getTotal());
        assertEquals(2, order.getItems().size());
        assertEquals("M", order.getItems().get(0).getSelectedSize());
        assertEquals("L", order.getItems().get(1).getSelectedSize());
        assertEquals(7, p.getStock());
        assertTrue(cart.isEmpty());
        verify(productRepository).save(p);
    }

    @Test
    void memberCheckoutUsesMemberPrice() {
        Product p = sampleProduct(1L, 5);
        cart.add(1L, "XL", 2);

        User member = new User();
        member.setId(10L);
        member.setName("Minh Khôi");
        member.setEmail("customer@triplet.local");
        member.setRole(Role.CUSTOMER);

        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(p));
        when(orderRepository.findByReference(anyString())).thenReturn(Optional.empty());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = orderService.placeOrder(
                member, member.getName(), member.getEmail(), "0909123456", "Q5 TP.HCM", cart);

        assertEquals(member, order.getUser());
        assertEquals(new BigDecimal("278000"), order.getSubtotal());
        assertEquals(new BigDecimal("308000"), order.getTotal());
        assertEquals(3, p.getStock());
    }

    @Test
    void checkoutAppliesPercentCoupon() {
        Product p = sampleProduct(1L, 10);
        cart.add(1L, "M", 2); // 318,000

        Coupon coupon = new Coupon();
        coupon.setCode("WELCOME10");
        coupon.setType(CouponType.PERCENT);
        coupon.setValue(new BigDecimal("10"));
        coupon.setActive(true);

        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(p));
        when(couponRepository.findByCodeIgnoreCase("WELCOME10")).thenReturn(Optional.of(coupon));
        when(orderRepository.findByReference(anyString())).thenReturn(Optional.empty());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = orderService.placeOrder(
                null, "Khách", "guest@test.com", "0909111222", "HCM", "welcome10", cart);

        assertEquals("WELCOME10", order.getCouponCode());
        assertEquals(new BigDecimal("318000"), order.getSubtotal());
        assertEquals(new BigDecimal("31800"), order.getDiscount());
        assertEquals(new BigDecimal("316200"), order.getTotal());
    }

    @Test
    void checkoutAppliesFixedCouponAndCapsDiscountAtSubtotal() {
        Product p = sampleProduct(1L, 10);
        cart.add(1L, "S", 1); // 159,000

        Coupon huge = new Coupon();
        huge.setCode("MEGA500K");
        huge.setType(CouponType.FIXED);
        huge.setValue(new BigDecimal("500000"));
        huge.setActive(true);

        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(p));
        when(couponRepository.findByCodeIgnoreCase("MEGA500K")).thenReturn(Optional.of(huge));
        when(orderRepository.findByReference(anyString())).thenReturn(Optional.empty());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order order = orderService.placeOrder(
                null, "Khách", "guest@test.com", "0909111222", "HCM", "MEGA500K", cart);

        assertEquals(new BigDecimal("159000"), order.getDiscount());
        assertEquals(new BigDecimal("30000"), order.getTotal());
        assertTrue(order.getTotal().signum() >= 0);
    }

    @Test
    void checkoutRejectsOutOfStockAcrossSizes() {
        Product p = sampleProduct(1L, 3);
        cart.add(1L, "M", 2);
        cart.add(1L, "L", 2); // total 4 > stock 3

        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(p));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                orderService.placeOrder(null, "Khách", "g@t.com", "0909111222", "HCM", cart));

        assertTrue(ex.getMessage().contains("chỉ còn 3"));
        assertEquals(3, p.getStock());
        assertFalse(cart.isEmpty());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkoutRejectsEmptyCart() {
        assertThrows(IllegalStateException.class, () ->
                orderService.placeOrder(null, "Khách", "g@t.com", "0909111222", "HCM", cart));
    }

    @Test
    void cancelRestoresStockAndBlocksDoubleCancel() {
        Product p = sampleProduct(1L, 5);
        Order order = new Order();
        order.setId(99L);
        order.setStatus(OrderStatus.CONFIRMED);
        OrderItem item = new OrderItem();
        item.setProduct(p);
        item.setProductName(p.getName());
        item.setQuantity(3);
        item.setUnitPrice(p.getGuestPrice());
        item.setLineTotal(p.getGuestPrice().multiply(BigDecimal.valueOf(3)));
        order.addItem(item);

        when(orderRepository.findByIdForUpdate(99L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(p));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order cancelled = orderService.updateStatus(99L, OrderStatus.CANCELLED);
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());
        assertEquals(8, p.getStock());
        verify(orderRepository, times(1)).findByIdForUpdate(99L);
        verify(productRepository, times(1)).findByIdForUpdate(1L);

        // Attempting to cancel again must fail and NOT restore stock a second time
        assertThrows(IllegalStateException.class, () -> orderService.updateStatus(99L, OrderStatus.CANCELLED));
        assertEquals(8, p.getStock());
    }

    @Test
    void statusTransitionsEnforceLifecycle() {
        Order order = new Order();
        order.setId(100L);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findByIdForUpdate(100L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(IllegalStateException.class, () -> orderService.updateStatus(100L, OrderStatus.COMPLETED));
        assertEquals(OrderStatus.CONFIRMED, orderService.updateStatus(100L, OrderStatus.CONFIRMED).getStatus());
        assertEquals(OrderStatus.SHIPPING, orderService.updateStatus(100L, OrderStatus.SHIPPING).getStatus());
        assertThrows(IllegalStateException.class, () -> orderService.updateStatus(100L, OrderStatus.CANCELLED));
        assertEquals(OrderStatus.COMPLETED, orderService.updateStatus(100L, OrderStatus.COMPLETED).getStatus());
        assertThrows(IllegalStateException.class, () -> orderService.updateStatus(100L, OrderStatus.CANCELLED));
    }
}
