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
import java.util.*;

@Service
public class ProductService {

    public static final long MAX_IMAGE_BYTES = 2L * 1024 * 1024;
    private static final Set<String> ALLOWED_IMAGE_EXTS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );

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

    public List<Product> searchAdmin(String keyword, Long categoryId, ProductStatus status) {
        String kw = keyword == null ? "" : keyword.trim();
        return productRepository.searchAdmin(kw, categoryId, status);
    }

    public List<Product> findRelated(Product product) {
        if (product == null || product.getCategory() == null || product.getId() == null) {
            return List.of();
        }
        return productRepository.findTop4ByStatusAndCategoryIdAndIdNotOrderByIdDesc(
                ProductStatus.ACTIVE, product.getCategory().getId(), product.getId());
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
        if (slug.isEmpty()) {
            throw new IllegalArgumentException("Slug sản phẩm không hợp lệ.");
        }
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
        if (form.getMemberPrice().compareTo(form.getGuestPrice()) > 0) {
            throw new IllegalArgumentException("Member price cannot exceed guest price.");
        }
        if (form.getStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }

        target.setDescription(form.getDescription());
        target.setGuestPrice(form.getGuestPrice());
        target.setMemberPrice(form.getMemberPrice());
        target.setStock(form.getStock());
        target.setSizes((form.getSizes() == null || form.getSizes().isBlank()) ? "S,M,L,XL" : form.getSizes().trim());
        target.setStatus(form.getStatus() == null ? ProductStatus.ACTIVE : form.getStatus());

        if (imageFile != null && !imageFile.isEmpty()) {
            target.setImagePath(storeImage(imageFile));
        } else if (form.getImagePath() != null && !form.getImagePath().isBlank()) {
            target.setImagePath(validateImagePath(form.getImagePath()));
        } else if (form.getId() == null) {
            target.setImagePath(null);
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

    public static List<String> parseSizes(Product product) {
        String raw = (product == null || product.getSizes() == null || product.getSizes().isBlank())
                ? "S,M,L,XL"
                : product.getSizes();
        return Arrays.stream(raw.split(","))
                .map(s -> s.trim().toUpperCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .toList();
    }

    public static boolean isValidSize(Product product, String size) {
        if (size == null || size.isBlank()) {
            return false;
        }
        String normalized = size.trim().toUpperCase(Locale.ROOT);
        return parseSizes(product).contains(normalized);
    }

    public static String validateImagePath(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            return null;
        }
        String path = rawPath.trim();
        String lower = path.toLowerCase(Locale.ROOT);
        if (lower.startsWith("javascript:") || lower.startsWith("data:") || lower.startsWith("vbscript:")) {
            throw new IllegalArgumentException("Unsafe image path is not allowed.");
        }
        boolean relativeOk = path.startsWith("/") && !path.startsWith("//") && !path.contains("..");
        boolean httpOk = lower.startsWith("http://") || lower.startsWith("https://");
        if (!relativeOk && !httpOk) {
            throw new IllegalArgumentException("Image path must start with '/' or http(s)://.");
        }
        return path;
    }

    Sort resolveSort(String sort) {
        if ("price_asc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.ASC, "guestPrice");
        }
        if ("price_desc".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.DESC, "guestPrice");
        }
        if ("name".equalsIgnoreCase(sort)) {
            return Sort.by(Sort.Direction.ASC, "name");
        }
        return Sort.by(Sort.Direction.DESC, "id");
    }

    String storeImage(MultipartFile file) throws IOException {
        if (file.getSize() > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("Image file must not exceed 2MB.");
        }

        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf('.'))
                    .replaceAll("[^a-zA-Z0-9.]", "")
                    .toLowerCase(Locale.ROOT);
        }
        if (!ALLOWED_IMAGE_EXTS.contains(ext)) {
            throw new IllegalArgumentException("Only .jpg, .jpeg, .png, .webp, and .gif images are allowed.");
        }

        String contentType = file.getContentType();
        if (contentType == null) {
            throw new IllegalArgumentException("Missing image Content-Type.");
        }
        String normalizedCt = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
        if (!ALLOWED_CONTENT_TYPES.contains(normalizedCt)) {
            throw new IllegalArgumentException("Unsupported image Content-Type: " + normalizedCt);
        }

        byte[] bytes = file.getBytes();
        if (bytes.length > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("Image file must not exceed 2MB.");
        }
        String detectedType = detectImageType(bytes);
        if (detectedType == null || !detectedType.equals(normalizedCt) || !extensionMatchesType(ext, detectedType)) {
            throw new IllegalArgumentException("File content does not match a valid JPEG, PNG, GIF, or WEBP image.");
        }

        Path root = Path.of(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(root);

        String filename = UUID.randomUUID() + ext;
        Path dest = root.resolve(filename).normalize();
        if (!dest.startsWith(root)) {
            throw new IOException("Invalid upload path");
        }
        Files.write(dest, bytes);
        return "/uploads/" + filename;
    }

    static String detectImageType(byte[] b) {
        if (b == null || b.length < 4) return null;
        if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (b.length >= 8
                && (b[0] & 0xFF) == 0x89 && b[1] == 0x50 && b[2] == 0x4E && b[3] == 0x47
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "image/png";
        }
        if (b.length >= 6
                && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8'
                && (b[4] == '7' || b[4] == '9') && b[5] == 'a') {
            return "image/gif";
        }
        if (b.length >= 12
                && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "image/webp";
        }
        return null;
    }

    private static boolean extensionMatchesType(String ext, String contentType) {
        return switch (contentType) {
            case "image/jpeg" -> ".jpg".equals(ext) || ".jpeg".equals(ext);
            case "image/png" -> ".png".equals(ext);
            case "image/gif" -> ".gif".equals(ext);
            case "image/webp" -> ".webp".equals(ext);
            default -> false;
        };
    }
}
