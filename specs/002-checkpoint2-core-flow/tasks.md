# Tasks — Checkpoint 02 (Core Flow)

> Owners: **Hữu Tài** (Backend/Leader) · **Tấn Tài** (Frontend Customer) · **Quốc Thắng** (Frontend Admin & Accounts)

## Phase 1 — Data & Core Backend
- [ ] **Hữu Tài:** Add `selectedSize` to `OrderItem` (and optional `sizes` to `Product`); update `DATABASE/schema.sql`.
- [ ] **Hữu Tài:** Expand `DataSeeder` + `DATABASE/sample-database-data.sql` to 15–25 Gen Z clothing products across 4–5 categories, 2 seed users, and 2–3 sample coupons.
- [ ] **Hữu Tài:** Extend `CartService` to key by `(productId, size)` + validate stock; add `GlobalModelAttributes` (`cartCount`, `isMember`).
- [ ] **Hữu Tài:** Write unit tests for `PricingService` and `CartService` (`mvn test` green).

## Phase 2 — Product Browsing & Guest Purchase Flow
- [ ] **Hữu Tài:** Implement `ProductService` (keyword search, category filter, price range, sort, slug lookup) & `ProductController` (`/products`, `/products/{slug}`).
- [ ] **Hữu Tài:** Implement `OrderService` (`@Transactional` checkout, stock check/decrement, `PricingService` totals, `OrderItem` snapshot, unique reference) & `CheckoutController` (`/checkout`, `/checkout/confirmation/{ref}`) + unit tests for `OrderService`.
- [ ] **Hữu Tài:** Implement `CartController` (`/cart`) and `CartApiController` (`/api/cart/add`, `/update`, `/remove` returning JSON).
- [ ] **Tấn Tài:** Polish `fragments/layout.html` (responsive navbar, search bar, live cart badge, CSRF meta tags) and `shop/home.html`.
- [ ] **Tấn Tài:** Build `shop/products.html` (search, category/price filter, sort, product cards) and `shop/product-detail.html` (size selector `S`/`M`/`L`/`XL`, stock badge, guest vs member price display, Add to Cart).
- [ ] **Tấn Tài:** Build `shop/cart.html`, `shop/checkout.html`, `shop/order-confirmation.html`, and `static/js/cart.js` (AJAX add/update/remove updating badge & totals without reload).

## Phase 3 — Customer Accounts & Member Pricing
- [ ] **Hữu Tài:** Implement `UserService` + `AuthController` (`/register`) and `AccountController` (`/account/profile`, `/account/orders`, `/account/orders/{ref}`).
- [ ] **Quốc Thắng:** Build `shop/register.html`, polish `shop/login.html`, and build `shop/profile.html`, `shop/orders.html`, `shop/order-detail.html`.
- [ ] **Quốc Thắng:** Verify login/register flow preserves session cart and immediately switches displayed prices to `memberPrice`.

## Phase 4 — Admin Management (`ROLE_ADMIN`)
- [ ] **Hữu Tài:** Implement `CategoryService` (with delete guard) & `AdminCategoryController`.
- [ ] **Hữu Tài:** Implement admin product CRUD (with delete guard + `ACTIVE`/`HIDDEN` toggle) & `AdminProductController`.
- [ ] **Hữu Tài:** Implement `AdminOrderController` (list & detail) and wire dashboard KPI counts in `AdminDashboardController`.
- [ ] **Quốc Thắng:** Build admin sidebar/layout & pages: `admin/dashboard.html`, `admin/categories.html`, `admin/products.html`, `admin/product-form.html`, `admin/orders.html`, `admin/order-detail.html`.

## Phase 5 — Responsive Polish & CP2 Verification
- [ ] **Quốc Thắng + Tấn Tài:** Test responsive layout on desktop and mobile widths (`<=768px`); fix overflow/table wrapping.
- [ ] **Quốc Thắng:** Capture wireframes / CP2 screenshots and draft initial test cases in `DOCUMENTATION/TEST_CASES.xlsx`.
- [ ] **Hữu Tài:** Verify clean DB boot with `docker compose up -d` + `mvn test` + full guest/member/admin walkthrough; merge `feature/*` -> `develop` -> tag CP2.
