-- TripleT Sample Data (PostgreSQL 16)
-- Matches DataSeeder.java: 4 categories, 16 Gen Z clothing products, 2 coupons.
-- Note: Default dev users (admin@triplet.local / admin123, customer@triplet.local / customer123)
-- are seeded with BCrypt hashes by DataSeeder on first Spring Boot startup.

INSERT INTO categories (name, slug) VALUES
    ('Áo thun', 'ao-thun'),
    ('Hoodie', 'hoodie'),
    ('Áo khoác', 'ao-khoac'),
    ('Quần basic', 'quan-basic')
ON CONFLICT (slug) DO NOTHING;

-- Áo thun (4)
INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun basic trắng', 'ao-thun-basic-trang',
       'Cotton 2 chiều 230gsm thấm hút tốt, form regular dễ phối đồ đi học hằng ngày.',
       159000.00, 139000.00, 50, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-thun'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun oversize đen', 'ao-thun-oversize-den',
       'Form rộng streetwear cổ bo dày dặn, chất cotton 250gsm đứng form.',
       199000.00, 179000.00, 40, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-thun'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun boxy wash xám', 'ao-thun-boxy-wash-xam',
       'Hiệu ứng wash vintage cá tính, dáng boxy trẻ trung chuẩn gu Gen Z.',
       219000.00, 195000.00, 35, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-thun'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo thun graphic TripleT', 'ao-thun-graphic-triplet',
       'In lụa sắc nét mặt lưng, cotton thoáng mát phù hợp mặc nhóm hoặc dạo phố.',
       229000.00, 199000.00, 30, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-thun'
ON CONFLICT (slug) DO NOTHING;

-- Hoodie (4)
INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Hoodie nỉ chân cua xám tiêu', 'hoodie-ni-chan-cua-xam-tieu',
       'Nỉ chân cua 380gsm ấm áp không xù lông, mũ 2 lớp đứng form.',
       389000.00, 349000.00, 25, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'hoodie'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Hoodie zip đen basic', 'hoodie-zip-den-basic',
       'Khóa kéo kim loại mượt, túi kangaroo rộng tiện lợi cho sinh viên.',
       419000.00, 379000.00, 28, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'hoodie'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Hoodie oversize kem bơ', 'hoodie-oversize-kem-bo',
       'Tông kem pastel dễ phối với quần jeans hoặc cargo, bo tay chắc chắn.',
       399000.00, 359000.00, 22, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'hoodie'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Hoodie boxy xanh rêu', 'hoodie-boxy-xanh-reu',
       'Dáng boxy gọn gàng tôn dáng, chất nỉ bông mềm mịn giữ ấm tốt.',
       429000.00, 389000.00, 20, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'hoodie'
ON CONFLICT (slug) DO NOTHING;

-- Áo khoác (4)
INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác dù 2 lớp đen', 'ao-khoac-du-2-lop-den',
       'Vải dù trượt nước nhẹ, lót lưới thoáng khí chống nắng và gió.',
       349000.00, 309000.00, 30, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-khoac'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác varsity phối tay kem', 'ao-khoac-varsity-phoi-tay-kem',
       'Phong cách college Mỹ năng động, nút bấm kim loại và bo sọc nổi bật.',
       499000.00, 449000.00, 18, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-khoac'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác bomber kaki rêu', 'ao-khoac-bomber-kaki-reu',
       'Chất kaki dày dặn, túi tay tiện dụng, phối hợp ăn ý cùng áo thun trắng.',
       459000.00, 415000.00, 24, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-khoac'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Áo khoác denim xanh nhạt', 'ao-khoac-denim-xanh-nhat',
       'Denim cotton 12oz wash nhẹ, form relaxed unisex mặc bền theo năm tháng.',
       529000.00, 479000.00, 15, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'ao-khoac'
ON CONFLICT (slug) DO NOTHING;

-- Quần basic (4)
INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Quần ống suông kaki đen', 'quan-ong-suong-kaki-den',
       'Kaki cotton ít nhăn, ống suông che khuyết điểm tốt, mặc đi học hay đi làm thêm.',
       319000.00, 285000.00, 35, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'quan-basic'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Quần jeans baggy xanh cổ điển', 'quan-jeans-baggy-xanh-co-dien',
       'Form baggy rộng rãi thoải mái vận động, denim mềm không thô cứng.',
       369000.00, 329000.00, 32, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'quan-basic'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Quần cargo túi hộp xám khói', 'quan-cargo-tui-hop-xam-khoi',
       'Thiết kế nhiều túi hộp streetwear, dây rút gấu điều chỉnh linh hoạt.',
       359000.00, 319000.00, 26, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'quan-basic'
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (category_id, name, slug, description, guest_price, member_price, stock, sizes, status)
SELECT id, 'Quần short nỉ basic đen', 'quan-short-ni-basic-den',
       'Lưng thun co giãn có dây rút, túi sâu đựng vừa điện thoại, mặc cực thoáng.',
       189000.00, 165000.00, 45, 'S,M,L,XL', 'ACTIVE'
FROM categories WHERE slug = 'quan-basic'
ON CONFLICT (slug) DO NOTHING;

-- Coupons (2)
INSERT INTO coupons (code, type, value, active) VALUES
    ('WELCOME10', 'PERCENT', 10.00, TRUE),
    ('STUDENT20K', 'FIXED', 20000.00, TRUE)
ON CONFLICT (code) DO NOTHING;
