package com.triplet.shop.dto;

import java.math.BigDecimal;

/** Price is already resolved (guest or member) by PricingService. */
public record ProductCardDto(Long id, String name, String slug, String imagePath, BigDecimal price) {
}
