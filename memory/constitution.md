# TripleT Project Constitution

> Non-negotiable engineering rules for **TripleT** (Gen Z student clothing e-commerce store).
> Keep this short. Every rule here prevents a real bug or grading deduction.

## 1. Tech Stack (Fixed)
- **Backend:** Java 17, Spring Boot 3.3.5, Spring MVC, Spring Security 6, Spring Data JPA
- **Frontend:** Thymeleaf (SSR) + vanilla JS (`fetch` for AJAX) + responsive CSS
- **Database:** PostgreSQL 16 (via Docker Compose)
- **Build & VCS:** Maven, Git (`https://github.com/Tayvivu/TrippleT_Web`)

## 2. Guest Checkout Is Non-Negotiable
- Visitors MUST browse, add to cart, and complete checkout **without logging in**.
- `Order.user` is nullable (`null` = guest order).
- `SecurityConfig` permits `/`, `/products/**`, `/cart/**`, `/api/cart/**`, `/checkout/**`, `/register`, `/login`, and static assets for anonymous users.
- Only `/account/**` and `/orders/**` require authentication; `/admin/**` requires `ROLE_ADMIN`.

## 3. Single Source of Truth for Pricing
- `PricingService` (`unitPrice(Product, boolean isMember)` and `lineTotal(Product, int qty, boolean isMember)`) is the **only** place that chooses `memberPrice` vs `guestPrice`.
- Never branch on `guestPrice`/`memberPrice` in controllers, Thymeleaf templates, or JS.
- Authenticated users (`auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)`) always pay `memberPrice`; guests pay `guestPrice`.

## 4. Server-Side Validation & Snapshots
- Never trust client-submitted prices, discounts, totals, or stock counts.
- On cart add/update and checkout:
  - Validate product exists, `status == ACTIVE`, and `quantity > 0 && quantity <= product.stock`.
  - Recalculate `subtotal`, `discount` (from active `Coupon`), `deliveryFee`, and `total` on the server.
  - Execute checkout inside `@Transactional`: re-check stock, decrement `product.stock`, and persist `Order` + `OrderItem`.
- `OrderItem` snapshots `productName`, `unitPrice`, and `lineTotal` at purchase time so later catalog edits never alter past orders.
- Delete guards: block deleting a `Category` that has products, and block deleting a `Product` referenced by `OrderItem` (hide via `ProductStatus.HIDDEN` instead).

## 5. Ponytail Simplicity
- Write the smallest change that satisfies the requirement.
- No SPA rewrite, no microservices, no unused abstractions, no extra dependencies unless strictly needed.
- Reuse `templates/fragments/layout.html` across pages; keep controllers thin and business logic in services.

## 6. Test-First for Money & Inventory
- Write JUnit 5 tests **before or alongside** implementing:
  - `PricingService` (guest vs member unit price & line total)
  - `CartService` (add, merge, update, remove, clear, count)
  - `OrderService` / checkout (guest & member totals, stock decrement, out-of-stock rejection)
  - `CouponService` (`PERCENT`, `FIXED`, inactive/invalid code, discount capped at subtotal)
- `mvn test` must stay green on `develop` and `main`.

## 7. Git Branching Rules
- `main`: stable, demo-ready checkpoints only. No direct commits.
- `develop`: integration branch for active milestone work.
- `feature/<short-name>`: one branch per task/feature; merge into `develop` after local test pass.

## 8. Submission Cleanliness
- `memory/` and `specs/` live at the repo root (outside `CODE/`) as working Spec Kit docs.
- Delete `memory/` and `specs/` before packaging the final Checkpoint 3 submission archive.
