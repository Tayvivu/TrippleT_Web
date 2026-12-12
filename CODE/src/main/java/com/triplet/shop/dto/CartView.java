package com.triplet.shop.dto;

import java.math.BigDecimal;
import java.util.List;

/** Cart summary DTO consumed by cart and checkout templates. */
public record CartView(
        List<CartItemView> items,
        int count,
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal deliveryFee,
        BigDecimal total
) {
    public static CartView of(List<CartItemView> items, BigDecimal discount, BigDecimal deliveryFee) {
        List<CartItemView> safeItems = items == null ? List.of() : items;
        int count = safeItems.stream().mapToInt(CartItemView::quantity).sum();
        BigDecimal subtotal = safeItems.stream()
                .map(CartItemView::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal safeDiscount = discount == null ? BigDecimal.ZERO : discount;
        if (safeDiscount.compareTo(subtotal) > 0) {
            safeDiscount = subtotal;
        }
        if (safeDiscount.signum() < 0) {
            safeDiscount = BigDecimal.ZERO;
        }
        BigDecimal safeDelivery = safeItems.isEmpty() || deliveryFee == null ? BigDecimal.ZERO : deliveryFee;
        BigDecimal total = subtotal.subtract(safeDiscount).add(safeDelivery);
        if (total.signum() < 0) {
            total = BigDecimal.ZERO;
        }
        return new CartView(safeItems, count, subtotal, safeDiscount, safeDelivery, total);
    }
}
