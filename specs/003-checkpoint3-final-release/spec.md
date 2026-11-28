# Checkpoint 03 — Final Release & Submission

- **Target:** Session 08 (Final demo & submission archive)
- **Goal:** Complete remaining e-commerce features (coupons, order status workflow, sales reports), containerize cleanly with Docker, execute tests, deliver report & demo video, and clean workspace for submission.

## Functional Requirements

### 1. Coupon System (Customer & Admin)
- **Customer Checkout:**
  - Input coupon code on `/checkout` (AJAX `/api/checkout/apply-coupon` or form submit).
  - Server validates `Coupon` exists and `active == true`.
  - Computes discount: `PERCENT` (`subtotal * value / 100`) or `FIXED` (`value`), capped at `subtotal` (total never negative).
  - Stores `couponCode` and `discount` on `Order`.
- **Admin Coupon Management (`/admin/coupons`):**
  - List, create, edit (`code`, `type`, `value`, `active`), toggle active/inactive, delete.
- **Unit Tests:** `CouponService` tests covering `PERCENT`, `FIXED`, invalid/inactive code, and discount > subtotal cap.

### 2. Order Status Workflow & Customer Management
- **Admin Order Status Update (`POST /admin/orders/{id}/status`):**
  - Valid transitions: `PENDING -> CONFIRMED -> SHIPPING -> COMPLETED`, or `PENDING/CONFIRMED -> CANCELLED`.
  - Moving an order to `CANCELLED` restores `Product.stock` inside `@Transactional`.
  - Filter orders by status and search by reference/customer.
- **Admin Customer View (`/admin/customers`):**
  - List registered customers (`Role.CUSTOMER`), order count, and toggle `active` status.
- **Customer Visibility:**
  - Updated status reflects immediately in `/account/orders` and `/account/orders/{ref}`.

### 3. Sales & Revenue Reports (`/admin/reports`)
- Date range filter (`from`, `to`, default last 30 days).
- Summary metrics: total revenue (`COMPLETED` orders), total order count, breakdown by `OrderStatus`, average order value.
- Top-selling products table (product name, units sold, revenue).

### 4. Optional Enhancements (Only After Core Is 100% Green)
- Product image file upload (stored under `uploads/` with static handler).
- Catalog pagination (`Pageable`).
- CSV export of orders/sales report.

### 5. Packaging & Deliverables
- **Docker Packaging:** Add `CODE/Dockerfile` (multi-stage Maven build + Eclipse Temurin 17 JRE) and update `CODE/docker-compose.yml` so `docker compose up --build` starts both PostgreSQL 16 and the TripleT app cleanly.
- **Test Cases (`DOCUMENTATION/TEST_CASES.xlsx`):** Complete functional, security (guest vs member vs admin), validation, and AJAX test cases with executed Pass/Fail results.
- **Final Report (`DOCUMENTATION/FINAL_REPORT.pdf`):** **<= 12 pages**, covering problem statement, architecture, ERD, key features/screenshots, test summary, team contributions, and setup guide.
- **Demo Video (`VIDEO/DEMO_LINK.txt`):** Unlisted/public YouTube link demonstrating guest checkout, member pricing, AJAX cart, coupons, admin CRUD, order status update, and sales report.
- **Submission Cleanup:**
  - Verify `DOCUMENTATION/STUDENT_INFO.md`, `DOCUMENTATION/SETUP.md`, `DATABASE/schema.sql`, `DATABASE/sample-database-data.sql`, and `README.md` are up to date.
  - **Delete `memory/` and `specs/`** from the root directory before creating the final submission archive (only `CODE/`, `DATA/`, `DATABASE/`, `DOCUMENTATION/`, `VIDEO/`, `README.md` remain).
