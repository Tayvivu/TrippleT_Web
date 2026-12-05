# Tasks — Checkpoint 03 (Final Release)

> Owners: **Hữu Tài** (Backend/Leader) · **Tấn Tài** (Frontend Customer) · **Quốc Thắng** (Frontend Admin, QA & Docs)

## Phase 1 — Coupons
- [ ] **Hữu Tài:** Implement `CouponService` (`validate`, `calculateDiscount`) + unit tests (`PERCENT`, `FIXED`, inactive, cap at subtotal).
- [ ] **Hữu Tài:** Integrate coupon application into `OrderService` + `/checkout` (and optional AJAX `/api/checkout/apply-coupon`); add `AdminCouponController` (`/admin/coupons`).
- [ ] **Tấn Tài:** Add coupon input & discount line UI to `shop/checkout.html` and `shop/order-confirmation.html`.
- [ ] **Quốc Thắng:** Build `admin/coupons.html` (list, create/edit form, active toggle).

## Phase 2 — Order Status & Sales Reports
- [ ] **Hữu Tài:** Add status transition endpoint (`POST /admin/orders/{id}/status`) with `@Transactional` stock restore on `CANCELLED` + status filter on `/admin/orders`.
- [ ] **Hữu Tài:** Implement `ReportService` & `AdminReportController` (`/admin/reports`: revenue by date range, order counts by status, top-selling products) and `AdminCustomerController` (`/admin/customers`).
- [ ] **Quốc Thắng:** Update `admin/orders.html` & `admin/order-detail.html` with status update controls; build `admin/reports.html` and `admin/customers.html`.

## Phase 3 — Docker, QA & Final Deliverables
- [ ] **Hữu Tài:** Add `CODE/Dockerfile` and update `CODE/docker-compose.yml`; verify clean `docker compose up --build` from empty DB.
- [ ] **Hữu Tài:** Run full `mvn test` suite and verify all backend tests pass.
- [ ] **Quốc Thắng + Tấn Tài:** Execute full end-to-end QA and record results in `DOCUMENTATION/TEST_CASES.xlsx`.
- [ ] **Quốc Thắng:** Write and export `DOCUMENTATION/FINAL_REPORT.pdf` (<= 12 pages).
- [ ] **Quốc Thắng (with team):** Record demo video, upload to YouTube, and save link in `VIDEO/DEMO_LINK.txt`.

## Phase 4 — Final Submission Cleanup
- [ ] **Hữu Tài:** Merge `develop` -> `main`, tag final release on GitHub (`Tayvivu/TrippleT_Web`).
- [ ] **Hữu Tài:** Delete `memory/` and `specs/` from the submission root and verify final archive contains only `CODE/`, `DATA/`, `DATABASE/`, `DOCUMENTATION/`, `VIDEO/`, `README.md`.
