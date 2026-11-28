package com.triplet.shop.service;

import com.triplet.shop.entity.Category;
import com.triplet.shop.repository.CategoryRepository;
import com.triplet.shop.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    public Optional<Category> findBySlug(String slug) {
        return categoryRepository.findBySlug(slug);
    }

    @Transactional
    public Category save(Category category) {
        String name = category.getName() == null ? "" : category.getName().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống.");
        }
        category.setName(name);

        String slug = (category.getSlug() == null || category.getSlug().isBlank())
                ? slugify(name)
                : slugify(category.getSlug());
        category.setSlug(slug);

        Optional<Category> existing = categoryRepository.findBySlug(slug);
        if (existing.isPresent() && !existing.get().getId().equals(category.getId())) {
            throw new IllegalArgumentException("Slug danh mục đã tồn tại: " + slug);
        }
        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        if (productRepository.existsByCategoryId(id)) {
            throw new IllegalStateException("Không thể xóa danh mục đang có sản phẩm.");
        }
        categoryRepository.deleteById(id);
    }

    public static String slugify(String input) {
        if (input == null) return "";
        String normalized = Normalizer.normalize(input.trim().replace("đ", "d").replace("Đ", "D"),
                Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
