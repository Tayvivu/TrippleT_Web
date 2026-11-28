package com.triplet.shop.config;

import com.triplet.shop.entity.*;
import com.triplet.shop.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Dev seed data. Extend to 15-25 products + coupons before CP2. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, CategoryRepository categories,
                      ProductRepository products, PasswordEncoder encoder) {
        this.users = users;
        this.categories = categories;
        this.products = products;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() == 0) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@triplet.local");
            admin.setPassword(encoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            users.save(admin);

            User c = new User();
            c.setName("Customer Demo");
            c.setEmail("customer@triplet.local");
            c.setPassword(encoder.encode("customer123"));
            users.save(c);
        }
        if (products.count() == 0) {
            Category tee = new Category();
            tee.setName("Áo thun");
            tee.setSlug("ao-thun");
            categories.save(tee);

            products.save(sample(tee, "Áo thun basic trắng", "ao-thun-basic-trang", "159000", "139000", 50));
            products.save(sample(tee, "Áo thun oversize đen", "ao-thun-oversize-den", "199000", "179000", 40));
        }
    }

    private Product sample(Category cat, String name, String slug, String guest, String member, int stock) {
        Product p = new Product();
        p.setCategory(cat);
        p.setName(name);
        p.setSlug(slug);
        p.setDescription("Sample product");
        p.setGuestPrice(new BigDecimal(guest));
        p.setMemberPrice(new BigDecimal(member));
        p.setStock(stock);
        return p;
    }
}
