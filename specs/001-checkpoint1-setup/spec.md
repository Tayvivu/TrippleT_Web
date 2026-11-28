# Checkpoint 01 — Project Setup & Foundation

- **Target:** Session 02 (Project initialization & architecture skeleton)
- **Repo:** `https://github.com/Tayvivu/TrippleT_Web` (`main <- develop <- feature/*`)
- **Team:**
  - **Nguyễn Hữu Tài** — Leader, Backend (setup, DB, Security, pricing, cart, checkout, coupons, orders, AJAX, admin logic, reports, Docker)
  - **Nguyễn Văn Tấn Tài** — Frontend Customer (layout, home, catalog/search/filter, product detail with sizes S/M/L/XL, cart, checkout, order confirmation, AJAX cart)
  - **Nguyễn Quốc Thắng** — Frontend Admin & Accounts (admin UI, login/register/profile/order history, responsive CSS, wireframes, test cases, report, video)

## Deliverables & Status

| Deliverable | Status | Location / Notes |
| --- | --- | --- |
| Project folder structure (`CODE/`, `DATA/`, `DATABASE/`, `DOCUMENTATION/`, `VIDEO/`) | Done | Root workspace |
| Git repo & branching convention (`main <- develop <- feature/*`) | Done | `Tayvivu/TrippleT_Web` |
| Spring Boot 3.3.5 + Maven + Docker PostgreSQL 16 setup | Done | `CODE/pom.xml`, `CODE/docker-compose.yml`, `CODE/.env.example`, `CODE/src/main/resources/application-example.properties` |
| Core JPA entities & enums (6 tables) | Done | `entity/{User,Category,Product,Coupon,Order,OrderItem}.java`, `{Role,ProductStatus,CouponType,OrderStatus}.java` |
| Spring Data JPA repositories (6 repos) | Done | `repository/*Repository.java` |
| Spring Security 6 + BCrypt + Guest-open rules | Done | `config/SecurityConfig.java`, `service/CustomUserDetailsService.java` |
| Pricing & Session Cart foundation | Done | `service/PricingService.java`, `service/CartService.java` |
| Dev seed data (2 users, 1 category, 2 products) | Done | `config/DataSeeder.java` (`admin@triplet.local/admin123`, `customer@triplet.local/customer123`) |
| Starter controllers & Thymeleaf pages | Done | `HomeController` (`/`, `/login`), `AdminDashboardController` (`/admin`), `layout.html`, `home.html`, `login.html`, `dashboard.html` |
| Setup & student info docs | Done | `DOCUMENTATION/SETUP.md`, `DOCUMENTATION/STUDENT_INFO.md` |
| Initial SQL scripts | Partial | `DATABASE/schema.sql` & `DATABASE/sample-database-data.sql` exist; must be expanded to match full CP2 seed data (15–25 products + coupons) |
| Unit test suite | Pending | Add JUnit tests for `PricingService`, `CartService`, checkout in CP2 |

## Handoff to Checkpoint 02
- Foundation compiles and serves `/` (DB-backed active products with guest/member price), `/login`, and `/admin` (protected by `ROLE_ADMIN`).
- Next milestone (`002-checkpoint2-core-flow`) builds the complete storefront, guest & member checkout, customer accounts, admin CRUD, AJAX cart, and full sample dataset.
