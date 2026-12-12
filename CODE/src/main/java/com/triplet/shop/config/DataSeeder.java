package com.triplet.shop.config;

import com.triplet.shop.entity.*;
import com.triplet.shop.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Dev seed data: 6 categories, 24 Gen Z streetwear products with studio photos, 2 users, 2 coupons. */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final CouponRepository coupons;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, CategoryRepository categories,
                      ProductRepository products, CouponRepository coupons,
                      PasswordEncoder encoder) {
        this.users = users;
        this.categories = categories;
        this.products = products;
        this.coupons = coupons;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedCatalog();
        seedCoupons();
    }

    private void seedUsers() {
        if (!users.existsByEmail("admin@triplet.local")) {
            User admin = new User();
            admin.setName("Admin TripleT");
            admin.setEmail("admin@triplet.local");
            admin.setPassword(encoder.encode("admin123"));
            admin.setPhone("0901000001");
            admin.setAddress("280 An Dương Vương, Q.5, TP.HCM");
            admin.setRole(Role.ADMIN);
            users.save(admin);
        }

        if (!users.existsByEmail("customer@triplet.local")) {
            User customer = new User();
            customer.setName("Nguyễn Minh Khôi");
            customer.setEmail("customer@triplet.local");
            customer.setPassword(encoder.encode("customer123"));
            customer.setPhone("0909123456");
            customer.setAddress("12 Nguyễn Văn Cừ, Q.5, TP.HCM");
            customer.setRole(Role.CUSTOMER);
            users.save(customer);
        }
    }

    private void seedCatalog() {
        Category men = findOrCreateCategory("Men", "men");
        Category women = findOrCreateCategory("Women", "women");
        Category aoThun = findOrCreateCategory("Áo thun", "ao-thun");
        Category hoodie = findOrCreateCategory("Hoodie", "hoodie");
        Category aoKhoac = findOrCreateCategory("Áo khoác", "ao-khoac");
        Category quanBasic = findOrCreateCategory("Quần basic", "quan-basic");

        List<ProductSpec> catalog = List.of(
            // Áo thun (3)
            new ProductSpec(aoThun, "Áo thun basic trắng", "ao-thun-basic-trang",
                    "Cotton 2 chiều 230gsm thấm hút tốt, form regular dễ phối đồ đi học hằng ngày.",
                    "/images/products/tee-white.jpg", "159000", "139000", 50, "S,M,L,XL"),
            new ProductSpec(aoThun, "Áo thun oversize đen", "ao-thun-oversize-den",
                    "Form rộng streetwear cổ bo dày dặn, chất cotton 250gsm đứng form.",
                    "/images/products/tee-black.jpg", "199000", "179000", 40, "S,M,L,XL,XXL"),
            new ProductSpec(aoThun, "Áo thun graphic TripleT", "ao-thun-graphic-triplet",
                    "In lụa sắc nét mặt lưng, cotton thoáng mát phù hợp mặc nhóm hoặc dạo phố.",
                    "/images/products/tee-white.jpg", "229000", "199000", 30, "S,M,L,XL"),

            // Hoodie (3)
            new ProductSpec(hoodie, "Hoodie nỉ chân cua xám tiêu", "hoodie-ni-chan-cua-xam-tieu",
                    "Nỉ chân cua 380gsm ấm áp không xù lông, mũ 2 lớp đứng form.",
                    "/images/products/hoodie-grey.jpg", "389000", "349000", 25, "S,M,L,XL"),
            new ProductSpec(hoodie, "Hoodie zip đen basic", "hoodie-zip-den-basic",
                    "Khóa kéo kim loại mượt, túi kangaroo rộng tiện lợi cho sinh viên.",
                    "/images/products/hoodie-grey.jpg", "419000", "379000", 28, "S,M,L,XL,XXL"),
            new ProductSpec(hoodie, "Hoodie boxy xanh rêu", "hoodie-boxy-xanh-reu",
                    "Dáng boxy gọn gàng tôn dáng, chất nỉ bông mềm mịn giữ ấm tốt.",
                    "/images/products/hoodie-cream.jpg", "429000", "389000", 18, "S,M,L,XL"),

            // Áo khoác (3)
            new ProductSpec(aoKhoac, "Áo khoác dù 2 lớp đen", "ao-khoac-du-2-lop-den",
                    "Vải dù trượt nước nhẹ, lót lưới thoáng khí chống nắng và gió.",
                    "/images/products/coat-charcoal.jpg", "349000", "309000", 30, "S,M,L,XL"),
            new ProductSpec(aoKhoac, "Áo khoác bomber kaki rêu", "ao-khoac-bomber-kaki-reu",
                    "Chất kaki dày dặn, túi tay tiện dụng, phối hợp ăn ý cùng áo thun trắng.",
                    "/images/products/jacket-varsity.jpg", "459000", "415000", 24, "S,M,L,XL,XXL"),
            new ProductSpec(aoKhoac, "Áo khoác denim xanh nhạt", "ao-khoac-denim-xanh-nhat",
                    "Denim cotton 12oz wash nhẹ, form relaxed unisex mặc bền theo năm tháng.",
                    "/images/products/jacket-denim.jpg", "529000", "479000", 15, "S,M,L,XL"),

            // Quần basic (3)
            new ProductSpec(quanBasic, "Quần ống suông kaki đen", "quan-ong-suong-kaki-den",
                    "Kaki cotton ít nhăn, ống suông che khuyết điểm tốt, mặc đi học hay đi làm thêm.",
                    "/images/products/pants-wide-stone.jpg", "319000", "285000", 35, "S,M,L,XL"),
            new ProductSpec(quanBasic, "Quần jeans baggy xanh cổ điển", "quan-jeans-baggy-xanh-co-dien",
                    "Form baggy rộng rãi thoải mái vận động, denim mềm không thô cứng.",
                    "/images/products/pants-cargo.jpg", "369000", "329000", 32, "S,M,L,XL"),
            new ProductSpec(quanBasic, "Quần short nỉ basic đen", "quan-short-ni-basic-den",
                    "Lưng thun co giãn có dây rút, túi sâu đựng vừa điện thoại, mặc cực thoáng.",
                    "/images/products/pants-wide-stone.jpg", "189000", "165000", 45, "S,M,L,XL"),

            // Men & Women — first 2 of 12
            new ProductSpec(men, "Áo thun boxy wash xám", "ao-thun-boxy-wash-xam",
                    "Hiệu ứng wash vintage cá tính, dáng boxy trẻ trung chuẩn gu streetwear nam.",
                    "/images/products/tee-black.jpg", "219000", "195000", 35, "S,M,L,XL,XXL"),
            new ProductSpec(women, "Áo thun nữ Essential White", "women-essential-white-tee",
                    "Cotton compact 220gsm mịn nhẹ, cổ tròn gọn gàng dễ layer cùng blazer hoặc cardigan.",
                    "/images/products/tee-white.jpg", "179000", "155000", 38, "XS,S,M,L,XL"),

            // Newest 10 (5 Men + 5 Women) — all 10 distinct studio images for homepage & catalog
            new ProductSpec(men, "Áo thun nam Heavyweight Boxy", "men-heavyweight-boxy-tee",
                    "Cotton heavyweight 280gsm vai trễ chuẩn form streetwear, giữ dáng suốt ngày dài.",
                    "/images/products/tee-black.jpg", "249000", "219000", 34, "S,M,L,XL,XXL"),
            new ProductSpec(women, "Áo thun nữ Relaxed Studio", "women-relaxed-studio-tee",
                    "Form relaxed vừa vặn, bề mặt vải mượt ít nhăn, tối giản cho lịch học và cà phê cuối tuần.",
                    "/images/products/tee-white.jpg", "209000", "185000", 27, "XS,S,M,L,XL"),
            new ProductSpec(men, "Hoodie nam nỉ xám tro Ash", "men-fleece-hoodie-ash",
                    "Nỉ dày 400gsm bo gấu chắc chắn, phom vai rộng thoải mái mang đậm chất urban.",
                    "/images/products/hoodie-grey.jpg", "439000", "395000", 21, "S,M,L,XL,XXL"),
            new ProductSpec(women, "Hoodie oversize kem bơ", "hoodie-oversize-kem-bo",
                    "Tông kem pastel dễ phối với quần jeans hoặc chân váy, bo tay mềm mại giữ ấm nhẹ.",
                    "/images/products/hoodie-cream.jpg", "399000", "359000", 22, "XS,S,M,L,XL"),
            new ProductSpec(men, "Áo khoác varsity phối tay kem", "ao-khoac-varsity-phoi-tay-kem",
                    "Phong cách college Mỹ năng động, nút bấm kim loại và bo sọc cổ điển nổi bật.",
                    "/images/products/jacket-varsity.jpg", "499000", "449000", 6, "S,M,L,XL"),
            new ProductSpec(women, "Áo khoác Denim Vintage nữ", "women-vintage-denim-jacket",
                    "Denim wash sáng cổ điển, phom cropped nhẹ tôn dáng, dễ phối mọi outfit thường ngày.",
                    "/images/products/jacket-denim.jpg", "519000", "469000", 14, "XS,S,M,L,XL"),
            new ProductSpec(men, "Áo khoác dạ dáng dài Charcoal", "men-charcoal-overcoat",
                    "Chất dạ pha wool mềm đứng phom, ve áo tối giản thanh lịch cho ngày se lạnh.",
                    "/images/products/coat-charcoal.jpg", "689000", "619000", 5, "S,M,L,XL,XXL"),
            new ProductSpec(women, "Blazer nữ dáng suông Oatmeal", "women-oatmeal-relaxed-blazer",
                    "Tông yến mạch trung tính sang nhẹ, lót lụa thoáng khí hợp đi thực tập lẫn dạo phố.",
                    "/images/products/blazer-oatmeal.jpg", "589000", "529000", 12, "XS,S,M,L,XL"),
            new ProductSpec(men, "Quần cargo túi hộp xám khói", "quan-cargo-tui-hop-xam-khoi",
                    "Thiết kế nhiều túi hộp streetwear nam tính, dây rút gấu điều chỉnh linh hoạt.",
                    "/images/products/pants-cargo.jpg", "359000", "319000", 26, "S,M,L,XL"),
            new ProductSpec(women, "Quần ống rộng xếp ly Stone", "women-wide-leg-stone-trousers",
                    "Vải tuyết mưa rủ nhẹ, cạp cao xếp ly đôi hack dáng và cực kỳ thoải mái khi di chuyển.",
                    "/images/products/pants-wide-stone.jpg", "379000", "339000", 4, "XS,S,M,L,XL")
        );

        for (ProductSpec spec : catalog) {
            Optional<Product> existingOpt = products.findBySlug(spec.slug());
            if (existingOpt.isPresent()) {
                Product existing = existingOpt.get();
                if (existing.getImagePath() == null || existing.getImagePath().isBlank()) {
                    existing.setImagePath(spec.imagePath());
                    existing.setCategory(spec.category());
                    existing.setSizes(spec.sizes());
                    products.save(existing);
                }
            } else {
                Product p = new Product();
                p.setCategory(spec.category());
                p.setName(spec.name());
                p.setSlug(spec.slug());
                p.setDescription(spec.description());
                p.setImagePath(spec.imagePath());
                p.setGuestPrice(new BigDecimal(spec.guestPrice()));
                p.setMemberPrice(new BigDecimal(spec.memberPrice()));
                p.setStock(spec.stock());
                p.setSizes(spec.sizes());
                p.setStatus(ProductStatus.ACTIVE);
                products.save(p);
            }
        }
    }

    private void seedCoupons() {
        if (!coupons.existsByCodeIgnoreCase("WELCOME10")) {
            Coupon c1 = new Coupon();
            c1.setCode("WELCOME10");
            c1.setType(CouponType.PERCENT);
            c1.setValue(new BigDecimal("10.00"));
            c1.setActive(true);
            coupons.save(c1);
        }

        if (!coupons.existsByCodeIgnoreCase("STUDENT20K")) {
            Coupon c2 = new Coupon();
            c2.setCode("STUDENT20K");
            c2.setType(CouponType.FIXED);
            c2.setValue(new BigDecimal("20000.00"));
            c2.setActive(true);
            coupons.save(c2);
        }
    }

    private Category findOrCreateCategory(String name, String slug) {
        return categories.findBySlug(slug).orElseGet(() -> {
            Category c = new Category();
            c.setName(name);
            c.setSlug(slug);
            return categories.save(c);
        });
    }

    private record ProductSpec(
            Category category,
            String name,
            String slug,
            String description,
            String imagePath,
            String guestPrice,
            String memberPrice,
            int stock,
            String sizes
    ) {}
}
