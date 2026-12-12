-- TripleT Sample Data (PostgreSQL 16)
-- Matches DataSeeder.java: 6 categories, 24 Gen Z streetwear products with studio photos, 2 coupons.
-- Note: Default dev users (admin@triplet.local / admin123, customer@triplet.local / customer123)
-- are seeded with BCrypt hashes by DataSeeder on first Spring Boot startup.

INSERT INTO categories (name, slug) VALUES
    ('Men', 'men'),
    ('Women', 'women'),
    ('Áo thun', 'ao-thun'),
    ('Hoodie', 'hoodie'),
    ('Áo khoác', 'ao-khoac'),
    ('Quần basic', 'quan-basic')
ON CONFLICT (slug) DO NOTHING;

-- Áo thun (3)
INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun basic trắng', 'ao-thun-basic-trang',
       'Cotton 2 chiều 230gsm thấm hút tốt, form regular dễ phối đồ đi học hằng ngày.',
       '/images/products/tee-white.jpg', 159000.00, 139000.00, 50, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-thun'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun oversize đen', 'ao-thun-oversize-den',
       'Form rộng streetwear cổ bo dày dặn, chất cotton 250gsm đứng form.',
       '/images/products/tee-black.jpg', 199000.00, 179000.00, 40, 'S,M,L,XL,XXL', 'ACTIVE'
FROM categories WHERE slug = 'ao-thun'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun graphic TripleT', 'ao-thun-graphic-triplet',
       'In lụa sắc nét mặt lưng, cotton thoáng mát phù hợp mặc nhóm hoặc dạo phố.',
       '/images/products/tee-white.jpg', 229000.00, 199000.00, 30, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-thun'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

-- Hoodie (3)
INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Hoodie nỉ chân cua xám tiêu', 'hoodie-ni-chan-cua-xam-tieu',
       'Nỉ chân cua 380gsm ấm áp không xù lông, mũ 2 lớp đứng form.',
       '/images/products/hoodie-grey.jpg', 389000.00, 349000.00, 25, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'hoodie'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Hoodie zip đen basic', 'hoodie-zip-den-basic',
       'Khóa kéo kim loại mượt, túi kangaroo rộng tiện lợi cho sinh viên.',
       '/images/products/hoodie-grey.jpg', 419000.00, 379000.00, 28, 'S,M,L,XL,XXL', 'ACTIVE'
FROM categories WHERE slug = 'hoodie'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Hoodie boxy xanh rêu', 'hoodie-boxy-xanh-reu',
       'Dáng boxy gọn gàng tôn dáng, chất nỉ bông mềm mịn giữ ấm tốt.',
       '/images/products/hoodie-cream.jpg', 429000.00, 389000.00, 18, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'hoodie'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

-- Áo khoác (3)
INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác dù 2 lớp đen', 'ao-khoac-du-2-lop-den',
       'Vải dù trượt nước nhẹ, lót lưới thoáng khí chống nắng và gió.',
       '/images/products/coat-charcoal.jpg', 349000.00, 309000.00, 30, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-khoac'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác bomber kaki rêu', 'ao-khoac-bomber-kaki-reu',
       'Chất kaki dày dặn, túi tay tiện dụng, phối hợp ăn ý cùng áo thun trắng.',
       '/images/products/jacket-varsity.jpg', 459000.00, 415000.00, 24, 'S,M,L,XL,XXL', 'ACTIVE'
FROM categories WHERE slug = 'ao-khoac'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác denim xanh nhạt', 'ao-khoac-denim-xanh-nhat',
       'Denim cotton 12oz wash nhẹ, form relaxed unisex mặc bền theo năm tháng.',
       '/images/products/jacket-denim.jpg', 529000.00, 479000.00, 15, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-khoac'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

-- Quần basic (3)
INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Quần ống suông kaki đen', 'quan-ong-suong-kaki-den',
       'Kaki cotton ít nhăn, ống suông che khuyết điểm tốt, mặc đi học hay đi làm thêm.',
       '/images/products/pants-wide-stone.jpg', 319000.00, 285000.00, 35, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'quan-basic'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Quần jeans baggy xanh cổ điển', 'quan-jeans-baggy-xanh-co-dien',
       'Form baggy rộng rãi thoải mái vận động, denim mềm không thô cứng.',
       '/images/products/pants-cargo.jpg', 369000.00, 329000.00, 32, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'quan-basic'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Quần short nỉ basic đen', 'quan-short-ni-basic-den',
       'Lưng thun co giãn có dây rút, túi sâu đựng vừa điện thoại, mặc cực thoáng.',
       '/images/products/pants-wide-stone.jpg', 189000.00, 165000.00, 45, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'quan-basic'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

-- Men (6) & Women (6) — newest 10 each have distinct studio photos
INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun boxy wash xám', 'ao-thun-boxy-wash-xam',
       'Hiệu ứng wash vintage cá tính, dáng boxy trẻ trung chuẩn gu streetwear nam.',
       '/images/products/tee-black.jpg', 219000.00, 195000.00, 35, 'S,M,L,XL,XXL', 'ACTIVE'
FROM categories WHERE slug = 'men'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun nữ Essential White', 'women-essential-white-tee',
       'Cotton compact 220gsm mịn nhẹ, cổ tròn gọn gàng dễ layer cùng blazer hoặc cardigan.',
       '/images/products/tee-white.jpg', 179000.00, 155000.00, 38, 'XS,S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'women'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun nam Heavyweight Boxy', 'men-heavyweight-boxy-tee',
       'Cotton heavyweight 280gsm vai trễ chuẩn form streetwear, giữ dáng suốt ngày dài.',
       '/images/products/tee-black.jpg', 249000.00, 219000.00, 34, 'S,M,L,XL,XXL', 'ACTIVE'
FROM categories WHERE slug = 'men'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun nữ Relaxed Studio', 'women-relaxed-studio-tee',
       'Form relaxed vừa vặn, bề mặt vải mượt ít nhăn, tối giản cho lịch học và cà phê cuối tuần.',
       '/images/products/tee-white.jpg', 209000.00, 185000.00, 27, 'XS,S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'women'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Hoodie nam nỉ xám tro Ash', 'men-fleece-hoodie-ash',
       'Nỉ dày 400gsm bo gấu chắc chắn, phom vai rộng thoải mái mang đậm chất urban.',
       '/images/products/hoodie-grey.jpg', 439000.00, 395000.00, 21, 'S,M,L,XL,XXL', 'ACTIVE'
FROM categories WHERE slug = 'men'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Hoodie oversize kem bơ', 'hoodie-oversize-kem-bo',
       'Tông kem pastel dễ phối với quần jeans hoặc chân váy, bo tay mềm mại giữ ấm nhẹ.',
       '/images/products/hoodie-cream.jpg', 399000.00, 359000.00, 22, 'XS,S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'women'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác varsity phối tay kem', 'ao-khoac-varsity-phoi-tay-kem',
       'Phong cách college Mỹ năng động, nút bấm kim loại và bo sọc cổ điển nổi bật.',
       '/images/products/jacket-varsity.jpg', 499000.00, 449000.00, 6, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'men'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác Denim Vintage nữ', 'women-vintage-denim-jacket',
       'Denim wash sáng cổ điển, phom cropped nhẹ tôn dáng, dễ phối mọi outfit thường ngày.',
       '/images/products/jacket-denim.jpg', 519000.00, 469000.00, 14, 'XS,S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'women'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác dạ dáng dài Charcoal', 'men-charcoal-overcoat',
       'Chất dạ pha wool mềm đứng phom, ve áo tối giản thanh lịch cho ngày se lạnh.',
       '/images/products/coat-charcoal.jpg', 689000.00, 619000.00, 5, 'S,M,L,XL,XXL', 'ACTIVE'
FROM categories WHERE slug = 'men'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Blazer nữ dáng suông Oatmeal', 'women-oatmeal-relaxed-blazer',
       'Tông yến mạch trung tính sang nhẹ, lót lụa thoáng khí hợp đi thực tập lẫn dạo phố.',
       '/images/products/blazer-oatmeal.jpg', 589000.00, 529000.00, 12, 'XS,S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'women'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Quần cargo túi hộp xám khói', 'quan-cargo-tui-hop-xam-khoi',
       'Thiết kế nhiều túi hộp streetwear nam tính, dây rút gấu điều chỉnh linh hoạt.',
       '/images/products/pants-cargo.jpg', 359000.00, 319000.00, 26, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'men'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

INSERT INTO products (category_id, name, slug, description, image_path, guest_price, member_price, stock, sizes, status)
SELECT id, 'Quần ống rộng xếp ly Stone', 'women-wide-leg-stone-trousers',
       'Vải tuyết mưa rủ nhẹ, cạp cao xếp ly đôi hack dáng và cực kỳ thoải mái khi di chuyển.',
       '/images/products/pants-wide-stone.jpg', 379000.00, 339000.00, 4, 'XS,S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'women'
ON CONFLICT (slug) DO UPDATE SET image_path = COALESCE(NULLIF(products.image_path, ''), EXCLUDED.image_path);

-- Coupons (2)
INSERT INTO coupons (code, type, value, active) VALUES
    ('WELCOME10', 'PERCENT', 10.00, TRUE),
    ('STUDENT20K', 'FIXED', 20000.00, TRUE)
ON CONFLICT (code) DO NOTHING;
