package com.triplet.shop.dto;

import com.triplet.shop.entity.Product;
import com.triplet.shop.entity.ProductStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter @Setter
public class ProductForm {

    private Long id;

    @NotBlank(message = "Product name is required.")
    @Size(max = 200, message = "Product name must be at most 200 characters.")
    private String name;

    @Size(max = 200, message = "Slug must be at most 200 characters.")
    private String slug;

    @NotNull(message = "Please select a category.")
    private Long categoryId;

    @NotNull(message = "Status is required.")
    private ProductStatus status = ProductStatus.ACTIVE;

    @NotNull(message = "Guest price is required.")
    @DecimalMin(value = "0", message = "Guest price must be 0 or greater.")
    private BigDecimal guestPrice;

    @NotNull(message = "Member price is required.")
    @DecimalMin(value = "0", message = "Member price must be 0 or greater.")
    private BigDecimal memberPrice;

    @Min(value = 0, message = "Stock cannot be negative.")
    private int stock;

    @Size(max = 50, message = "Sizes must be at most 50 characters.")
    private String sizes = "S,M,L,XL";

    @Size(max = 500, message = "Image path must be at most 500 characters.")
    private String imagePath;

    @Size(max = 5000, message = "Description must be at most 5000 characters.")
    private String description;

    public static ProductForm fromEntity(Product p) {
        ProductForm form = new ProductForm();
        form.setId(p.getId());
        form.setName(p.getName());
        form.setSlug(p.getSlug());
        form.setCategoryId(p.getCategory() != null ? p.getCategory().getId() : null);
        form.setStatus(p.getStatus() == null ? ProductStatus.ACTIVE : p.getStatus());
        form.setGuestPrice(p.getGuestPrice());
        form.setMemberPrice(p.getMemberPrice());
        form.setStock(p.getStock());
        form.setSizes(p.getSizes() == null ? "S,M,L,XL" : p.getSizes());
        form.setImagePath(p.getImagePath());
        form.setDescription(p.getDescription());
        return form;
    }

    public Product toProductEntity() {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setSlug(slug);
        p.setStatus(status == null ? ProductStatus.ACTIVE : status);
        p.setGuestPrice(guestPrice);
        p.setMemberPrice(memberPrice);
        p.setStock(stock);
        p.setSizes(sizes);
        p.setImagePath(imagePath);
        p.setDescription(description);
        return p;
    }
}
