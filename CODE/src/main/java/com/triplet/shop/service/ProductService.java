package com.triplet.shop.service;

import com.triplet.shop.entity.Category;
import com.triplet.shop.entity.Product;
import com.triplet.shop.entity.ProductStatus;
import com.triplet.shop.repository.CategoryRepository;
import com.triplet.shop.repository.OrderItemRepository;
import com.triplet.shop.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class ProductService {

    private static final Set<String> ALLOWED_IMAGE_EXTS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OrderItemRepository orderItemRepository;
    private final String uploadDir;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository,
                          OrderItemRepository orderItemRepository,
                          @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.orderItemRepository = orderItemRepository;
        this.uploadDir = uploadDir;
    }

    public List<Product> browseActive(String keyword, String categorySlug,
                                      BigDecimal minPrice, BigDecimal maxPrice, String sort) {
        String kw = keyword == null ? "" : keyword.trim();
        String cat = categorySlug == null ? "" : categorySlug.trim();
        Sort sortSpec = resolveSort(sort);
        return productRepository.searchActive(kw, cat, minPrice, maxPrice, sortSpec);
    }

    public Optional<Product> getBySlug(String slug) {
        return productRepository.findBySlug(slug);
    }

    public List<Product> findAll() {
        return productRepository.findAllWithCategory();
    }

    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    public Optional<Product> findWithCategoryById(Long id) {
        return productRepository.findWithCategoryById(id);
    }

    @Transactional
    public Product save(Product form, Long categoryId, MultipartFile imageFile) throws IOException {
        Product target = (form.getId() != null)
                ? productRepository.findById(form.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm."))
                : new Product();

        String name = form.getName() == null ? "" : form.getName().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống.");
        }
        target.setName(name);

        String slug = (form.getSlug() == null || form.getSlug().isBlank())
                ? CategoryService.slugify(name)
                : CategoryService.slugify(form.getSlug());
        Optional<Product> bySlug = productRepository.findBySlug(slug);
        if (bySlug.isPresent() && !bySlug.get().getId().equals(target.getId())) {
            throw new IllegalArgumentException("Slug sản phẩm đã tồn tại: " + slug);
        }
        target.setSlug(slug);

        if (categoryId != null) {
            Category cat = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new IllegalArgumentException("Danh mục không hợp lệ."));
            target.setCategory(cat);
        } else {
            target.setCategory(null);
        }

        if (form.getGuestPrice() == null || form.getGuestPrice().compareTo(BigDecimal.ZERO) < 0
                || form.getMemberPrice() == null || form.getMemberPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá bán và giá thành viên phải lớn hơn hoặc bằng 0.");
        }

        target.setDescription(form.getDescription());
        target.setGuestPrice(form.getGuestPrice());
        target.setMemberPrice(form.getMemberPrice());
        target.setStock(Math.max(0, form.getStock()));
        target.setSizes((form.getSizes() == null || form.getSizes().isBlank()) ? "S,M,L,XL" : form.getSizes().trim());
        target.setStatus(form.getStatus() == null ? ProductStatus.ACTIVE : form.getStatus());

        if (imageFile != null && !imageFile.isEmpty()) {
            target.setImagePath(storeImage(imageFile));
        } else if (form.getImagePath() != null && !form.getImagePath().isBlank()) {
            target.setImagePath(form.getImagePath().trim());
        }

        return productRepository.save(target);
    }

    @Transactional
    public Product toggleStatus(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm."));
        p.setStatus(p.getStatus() == ProductStatus.ACTIVE ? ProductStatus.HIDDEN : ProductStatus.ACTIVE);
        return productRepository.save(p);
    }

    /**
     * Hard-deletes product if never ordered; otherwise soft-hides (HIDDEN) and returns false.
     */
    @Transactional
    public boolean deleteOrHide(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm."));
        if (orderItemRepository.existsByProductId(id)) {
            p.setStatus(ProductStatus.HIDDEN);
            productRepository.save(p);
            return false;
        }
        productRepository.delete(p);
        return true;
    }

    private Sort resolveSort(String sort) {
        if ("price_asc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.ASC, "guestPrice");
        }
        if ("price_desc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "guestPrice");
        }
        return Sort.by(Sort.Direction.DESC, "id");
    }

    private String storeImage(MultipartFile file) throws IOException {
        Path root = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);

        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'))
                    .replaceAll("[^a-zA-Z0-9.]", "")
                    .toLowerCase(Locale.ROOT);
        }
        if (!ALLOWED_IMAGE_EXTS.contains(ext)) {
            throw new IllegalArgumentException("Chỉ chấp nhận ảnh định dạng .jpg, .jpeg, .png, .webp hoặc .gif.");
        }
        String filename = UUID.randomUUID() + ext;
        Path dest = root.resolve(filename).normalize();
        if (!dest.startsWith(root)) {
            throw new IOException("Invalid upload path");
        }
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/" + filename;
    }
}
