package com.triplet.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class CategoryForm {

    private Long id;

    @NotBlank(message = "Category name is required.")
    @Size(max = 120, message = "Category name must be at most 120 characters.")
    private String name;

    @Size(max = 120, message = "Slug must be at most 120 characters.")
    private String slug;
}
