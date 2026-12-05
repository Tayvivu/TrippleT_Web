package com.triplet.shop.service;

import com.triplet.shop.entity.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/** Single source of truth for price. Cart, checkout and order all call this. */
@Service
public class PricingService {

    public BigDecimal unitPrice(Product p, boolean isMember) {
        return isMember ? p.getMemberPrice() : p.getGuestPrice();
    }

    public BigDecimal lineTotal(Product p, int qty, boolean isMember) {
        return unitPrice(p, isMember).multiply(BigDecimal.valueOf(qty));
    }
}
