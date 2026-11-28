package com.triplet.shop;

import com.triplet.shop.entity.*;
import com.triplet.shop.repository.OrderRepository;
import com.triplet.shop.repository.ProductRepository;
import com.triplet.shop.service.CartService;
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

    private OrderService orderService;
    private CartService cart;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, productRepository,
                new PricingService(), new BigDecimal("30000"));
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
    void checkoutRejectsOutOfStockAcrossSizes() {
        Product p = sampleProduct(1L, 3);
        cart.add(1L, "M", 2);
        cart.add(1L, "L", 2); // total 4 > stock 3

        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(p));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                orderService.placeOrder(null, "Khách", "g@t.com", "0909", "HCM", cart));

        assertTrue(ex.getMessage().contains("chỉ còn 3"));
        assertEquals(3, p.getStock());
        assertFalse(cart.isEmpty());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void checkoutRejectsEmptyCart() {
        assertThrows(IllegalStateException.class, () ->
                orderService.placeOrder(null, "Khách", "g@t.com", "0909", "HCM", cart));
    }
}
