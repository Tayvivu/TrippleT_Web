# Checkpoint 02 — Core E-Commerce Flow

- **Target:** Session 06 (Mid-term working demo)
- **Goal:** End-to-end usable Gen Z clothing store with DB-backed browsing, guest & member checkout, customer accounts, admin CRUD, and at least one AJAX interaction.

## Functional Requirements

### 1. DB-Backed Product Browsing (Customer)
- **Home (`/`):** Featured/active products from PostgreSQL, category quick links, price resolved via `PricingService`.
- **Catalog (`/products`):**
  - Only `ProductStatus.ACTIVE` products shown.
  - Search by keyword (product name/description, case-insensitive).
  - Filter by `category` (slug/id) and price range (`minPrice`, `maxPrice`).
  - Sort by newest, price ascending, price descending.
- **Product Detail (`/products/{slug}`):**
  - Name, category, description, image, stock badge (`In stock` / `Out of stock`).
  - Price display: guest sees `guestPrice` (+ subtle hint of `memberPrice` to encourage signup); logged-in member sees `memberPrice`.
  - Clothing size selector (`S`, `M`, `L`, `XL`) and quantity input (`1..stock`).

### 2. Guest Purchase Flow (No Login Required)
- **Session Cart (`/cart`):**
  - Add item (product + size + qty), update qty, remove item, view subtotal.
  - Server-side stock validation on add/update.
- **Checkout (`/checkout`):**
  - Guest enters `customerName`, `email`, `phone`, `address`.
  - Displays itemized summary, subtotal, delivery fee (flat or free-over-threshold rule), and total.
  - Simulated payment confirmation (`paymentMethod = "SIMULATED"`).
  - Server creates `Order` (`user = null`, unique `reference` e.g. `TT-YYYYMMDD-XXXX`, `status = PENDING`), creates `OrderItem` snapshots, decrements `Product.stock`, and clears session cart.
- **Order Confirmation (`/checkout/confirmation/{reference}`):**
  - Displays order reference, shipping info, items, totals, and status.

### 3. Customer Accounts & Member Pricing
- **Register (`/register`):** Name, unique email, password (BCrypt), optional phone/address. Creates `Role.CUSTOMER`.
- **Login / Logout (`/login`, `/logout`):** Existing Spring Security form login; preserves session cart across login so prices automatically re-evaluate to `memberPrice`.
- **Profile (`/account/profile`):** View and update `name`, `phone`, `address` (email read-only).
- **Order History (`/account/orders`, `/account/orders/{reference}`):** List authenticated user's orders (newest first) and view order detail.
- **Member Pricing:** Authenticated customers automatically receive `memberPrice` via `PricingService` on home, catalog, detail, cart, and checkout.

### 4. Admin Management (`ROLE_ADMIN`)
- **Dashboard (`/admin`):** Quick counts (products, categories, orders, pending orders) + navigation.
- **Categories (`/admin/categories`):** List, create, edit, delete (blocked with flash error if category has products).
- **Products (`/admin/products`):** List, create, edit (`category`, `name`, `slug`, `description`, `imagePath`, `guestPrice`, `memberPrice`, `stock`, `status`), toggle `ACTIVE`/`HIDDEN`, delete (blocked if referenced in `order_items`).
- **Basic Order Management (`/admin/orders`, `/admin/orders/{id}`):** List all orders (guest & member) with status badge and view order detail/items.

### 5. AJAX Interaction (>= 1 Required)
- **AJAX Cart API (`/api/cart/add`, `/api/cart/update`, `/api/cart/remove`):**
  - Returns JSON `{ success, message, cartCount, subtotal, lineTotal }`.
  - Updates navbar cart badge, line totals, and cart subtotal without full page reload.
  - Includes CSRF token header (`X-CSRF-TOKEN`) from layout meta tag.

### 6. Responsive UI & Data Assets
- **Responsive UI:** Shared `fragments/layout.html` works cleanly on desktop (>=1024px) and mobile (<=768px) with responsive nav, product grid, tables, and forms.
- **DB Scripts & Sample Data:**
  - `DATABASE/schema.sql` matches all 6 JPA tables and constraints.
  - `DATABASE/sample-database-data.sql` + `DataSeeder` provide 15–25 Gen Z clothing products across 4–5 categories (`Áo thun`, `Hoodie`, `Quần jeans`, `Áo khoác`, `Phụ kiện`), 2 seed accounts, and 2–3 sample coupons.
- **Progress Note:** Short status summary in `README.md` or CP2 demo notes listing completed vs CP3-deferred features.

## Out of Scope for CP2 (Deferred to CP3)
- Coupon apply/validation UI & Admin coupon CRUD
- Admin order status workflow & stock restore on cancel
- Sales/revenue report dashboard
- Full Docker app image packaging, `TEST_CASES.xlsx` execution, `FINAL_REPORT.pdf`, and demo video

## Acceptance Criteria
1. Guest can browse, search/filter, pick a size, add to cart via AJAX, and place an order without logging in; stock decrements in DB.
2. Newly registered customer logs in, sees lower `memberPrice`, places an order, and sees it in `/account/orders`.
3. Admin logs in, creates/edits a category and product, sees delete guards work, and views placed orders in `/admin/orders`.
4. `mvn test` passes unit tests for `PricingService`, `CartService`, and `OrderService`.
