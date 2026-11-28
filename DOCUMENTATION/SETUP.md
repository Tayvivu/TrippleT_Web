# Setup and Usage Instructions

## 1. Prerequisites
- JDK 17+
- Apache Maven 3.9+
- Docker Desktop (for PostgreSQL 16)

## 2. Database & Configuration
```bash
cd CODE
cp .env.example .env
# Edit .env and set DB_USER / DB_PASSWORD
docker compose up -d db

cp src/main/resources/application-example.properties src/main/resources/application.properties
# Match spring.datasource.username and spring.datasource.password with .env
```
Schema and seed SQL reference files are in `DATABASE/schema.sql` and `DATABASE/sample-database-data.sql`.

## 3. Run Application
```bash
cd CODE
mvn spring-boot:run
```
- App URL: `http://localhost:8080`

## 4. Seed Accounts (Dev Only)
| Role | Email | Password |
|---|---|---|
| Admin | `admin@triplet.local` | `admin123` |
| Customer (Member) | `customer@triplet.local` | `customer123` |

## 5. Quick Demo Flow
- **Guest checkout**: Browse catalog, add items to cart (regular price), apply coupon if any, and complete simulated checkout without logging in.
- **Member pricing**: Sign in with `customer@triplet.local` / `customer123` to see member-discounted prices automatically applied in catalog, cart, and checkout.
- **Admin**: Sign in with `admin@triplet.local` / `admin123` to manage products, categories, coupons, and orders.
