package com.triplet.shop;

import com.triplet.shop.entity.Product;
import com.triplet.shop.service.PricingService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingServiceTest {

    private final PricingService pricing = new PricingService();

    private Product product() {
        Product p = new Product();
        p.setGuestPrice(new BigDecimal("100000"));
        p.setMemberPrice(new BigDecimal("90000"));
        return p;
    }

    @Test
    void guestGetsGuestPrice() {
        assertEquals(new BigDecimal("100000"), pricing.unitPrice(product(), false));
    }

    @Test
    void memberGetsMemberPrice() {
        assertEquals(new BigDecimal("90000"), pricing.unitPrice(product(), true));
    }
}
