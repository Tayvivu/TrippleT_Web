package com.triplet.shop.config;

import com.triplet.shop.entity.*;
import com.triplet.shop.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** Dev seed data: 4 categories, 16 Gen Z products, 2 users, 2 coupons. */
@Component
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
        if (users.count() > 0) return;

        User admin = new User();
        admin.setName("Admin TripleT");
        admin.setEmail("admin@triplet.local");
        admin.setPassword(encoder.encode("admin123"));
        admin.setPhone("0901000001");
        admin.setAddress("280 An Dương Vương, Q.5, TP.HCM");
        admin.setRole(Role.ADMIN);
        users.save(admin);

        User customer = new User();
        customer.setName("Nguyễn Minh Khôi");
        customer.setEmail("customer@triplet.local");
        customer.setPassword(encoder.encode("customer123"));
        customer.setPhone("0909123456");
        customer.setAddress("12 Nguyễn Văn Cừ, Q.5, TP.HCM");
        customer.setRole(Role.CUSTOMER);
        users.save(customer);
    }

    private void seedCatalog() {
        if (products.count() > 0) return;

        Category aoThun = findOrCreateCategory("Áo thun", "ao-thun");
        Category hoodie = findOrCreateCategory("Hoodie", "hoodie");
        Category aoKhoac = findOrCreateCategory("Áo khoác", "ao-khoac");
        Category quanBasic = findOrCreateCategory("Quần basic", "quan-basic");

        List<Product> catalog = List.of(
            // Áo thun (4)
            product(aoThun, "Áo thun basic trắng", "ao-thun-basic-trang",
                    "Cotton 2 chiều 230gsm thấm hút tốt, form regular dễ phối đồ đi học hằng ngày.",
                    "159000", "139000", 50, "S,M,L,XL"),
            product(aoThun, "Áo thun oversize đen", "ao-thun-oversize-den",
                    "Form rộng streetwear cổ bo dày dặn, chất cotton 250gsm đứng form.",
                    "199000", "179000", 40, "S,M,L,XL"),
            product(aoThun, "Áo thun boxy wash xám", "ao-thun-boxy-wash-xam",
                    "Hiệu ứng wash vintage cá tính, dáng boxy trẻ trung chuẩn gu Gen Z.",
                    "219000", "195000", 35, "S,M,L,XL"),
            product(aoThun, "Áo thun graphic TripleT", "ao-thun-graphic-triplet",
                    "In lụa sắc nét mặt lưng, cotton thoáng mát phù hợp mặc nhóm hoặc dạo phố.",
                    "229000", "199000", 30, "S,M,L,XL"),

            // Hoodie (4)
            product(hoodie, "Hoodie nỉ chân cua xám tiêu", "hoodie-ni-chan-cua-xam-tieu",
                    "Nỉ chân cua 380gsm ấm áp không xù lông, mũ 2 lớp đứng form.",
                    "389000", "349000", 25, "S,M,L,XL"),
            product(hoodie, "Hoodie zip đen basic", "hoodie-zip-den-basic",
                    "Khóa kéo kim loại mượt, túi kangaroo rộng tiện lợi cho sinh viên.",
                    "419000", "379000", 28, "S,M,L,XL"),
            product(hoodie, "Hoodie oversize kem bơ", "hoodie-oversize-kem-bo",
                    "Tông kem pastel dễ phối với quần jeans hoặc cargo, bo tay chắc chắn.",
                    "399000", "359000", 22, "S,M,L,XL"),
            product(hoodie, "Hoodie boxy xanh rêu", "hoodie-boxy-xanh-reu",
                    "Dáng boxy gọn gàng tôn dáng, chất nỉ bông mềm mịn giữ ấm tốt.",
                    "429000", "389000", 20, "S,M,L,XL"),

            // Áo khoác (4)
            product(aoKhoac, "Áo khoác dù 2 lớp đen", "ao-khoac-du-2-lop-den",
                    "Vải dù trượt nước nhẹ, lót lưới thoáng khí chống nắng và gió.",
                    "349000", "309000", 30, "S,M,L,XL"),
            product(aoKhoac, "Áo khoác varsity phối tay kem", "ao-khoac-varsity-phoi-tay-kem",
                    "Phong cách college Mỹ năng động, nút bấm kim loại và bo sọc nổi bật.",
                    "499000", "449000", 18, "S,M,L,XL"),
            product(aoKhoac, "Áo khoác bomber kaki rêu", "ao-khoac-bomber-kaki-reu",
                    "Chất kaki dày dặn, túi tay tiện dụng, phối hợp ăn ý cùng áo thun trắng.",
                    "459000", "415000", 24, "S,M,L,XL"),
            product(aoKhoac, "Áo khoác denim xanh nhạt", "ao-khoac-denim-xanh-nhat",
                    "Denim cotton 12oz wash nhẹ, form relaxed unisex mặc bền theo năm tháng.",
                    "529000", "479000", 15, "S,M,L,XL"),

            // Quần basic (4)
            product(quanBasic, "Quần ống suông kaki đen", "quan-ong-suong-kaki-den",
                    "Kaki cotton ít nhăn, ống suông che khuyết điểm tốt, mặc đi học hay đi làm thêm.",
                    "319000", "285000", 35, "S,M,L,XL"),
            product(quanBasic, "Quần jeans baggy xanh cổ điển", "quan-jeans-baggy-xanh-co-dien",
                    "Form baggy rộng rãi thoải mái vận động, denim mềm không thô cứng.",
                    "369000", "329000", 32, "S,M,L,XL"),
            product(quanBasic, "Quần cargo túi hộp xám khói", "quan-cargo-tui-hop-xam-khoi",
                    "Thiết kế nhiều túi hộp streetwear, dây rút gấu điều chỉnh linh hoạt.",
                    "359000", "319000", 26, "S,M,L,XL"),
            product(quanBasic, "Quần short nỉ basic đen", "quan-short-ni-basic-den",
                    "Lưng thun co giãn có dây rút, túi sâu đựng vừa điện thoại, mặc cực thoáng.",
                    "189000", "165000", 45, "S,M,L,XL")
        );
        products.saveAll(catalog);
    }

    private void seedCoupons() {
        if (coupons.count() > 0) return;

        Coupon c1 = new Coupon();
        c1.setCode("WELCOME10");
        c1.setType(CouponType.PERCENT);
        c1.setValue(new BigDecimal("10.00"));
        c1.setActive(true);
        coupons.save(c1);

        Coupon c2 = new Coupon();
        c2.setCode("STUDENT20K");
        c2.setType(CouponType.FIXED);
        c2.setValue(new BigDecimal("20000.00"));
        c2.setActive(true);
        coupons.save(c2);
    }

    private Category findOrCreateCategory(String name, String slug) {
        return categories.findBySlug(slug).orElseGet(() -> {
            Category c = new Category();
            c.setName(name);
            c.setSlug(slug);
            return categories.save(c);
        });
    }

    private Product product(Category cat, String name, String slug, String desc,
                            String guest, String member, int stock, String sizes) {
        Product p = new Product();
        p.setCategory(cat);
        p.setName(name);
        p.setSlug(slug);
        p.setDescription(desc);
        p.setGuestPrice(new BigDecimal(guest));
        p.setMemberPrice(new BigDecimal(member));
        p.setStock(stock);
        p.setSizes(sizes);
        p.setStatus(ProductStatus.ACTIVE);
        return p;
    }
}
