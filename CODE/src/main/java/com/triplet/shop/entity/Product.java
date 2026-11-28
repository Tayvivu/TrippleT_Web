package com.triplet.shop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter @Setter
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String imagePath;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal guestPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal memberPrice;

    @Column(nullable = false)
    private int stock;

    @Column(length = 50)
    private String sizes = "S,M,L,XL";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProductStatus status = ProductStatus.ACTIVE;
}
