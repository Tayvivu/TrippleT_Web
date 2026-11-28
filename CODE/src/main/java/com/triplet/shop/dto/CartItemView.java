package com.triplet.shop.dto;

import java.math.BigDecimal;

/** Resolved cart line item with guest/member pricing applied. */
public record CartItemView(
        Long productId,
        String name,
        String slug,
        String imagePath,
        String size,
        int quantity,
        int stock,
        BigDecimal unitPrice,
        BigDecimal lineTotal
) {
}
