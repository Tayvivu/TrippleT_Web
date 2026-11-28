# Data Model — TripleT

Matches JPA entities in `CODE/src/main/java/com/triplet/shop/entity/`.

## Entity-Relationship Diagram

```mermaid
erDiagram
    users ||--o{ orders : places
    categories ||--o{ products : contains
    orders ||--|{ order_items : has
    products ||--o{ order_items : referenced_by

    users {
        BIGINT id PK
        VARCHAR name "NOT NULL"
        VARCHAR email UK "NOT NULL"
        VARCHAR password "NOT NULL (BCrypt)"
        VARCHAR phone
        VARCHAR address
        VARCHAR role "NOT NULL (CUSTOMER|ADMIN)"
        BOOLEAN active "NOT NULL DEFAULT true"
    }

    categories {
        BIGINT id PK
        VARCHAR name "NOT NULL"
        VARCHAR slug UK "NOT NULL"
    }

    products {
        BIGINT id PK
        BIGINT category_id FK
        VARCHAR name "NOT NULL"
        VARCHAR slug UK "NOT NULL"
        TEXT description
        VARCHAR image_path
        NUMERIC_12_2 guest_price "NOT NULL"
        NUMERIC_12_2 member_price "NOT NULL"
        INT stock "NOT NULL"
        VARCHAR status "NOT NULL (ACTIVE|HIDDEN)"
    }

    coupons {
        BIGINT id PK
        VARCHAR code UK "NOT NULL"
        VARCHAR type "NOT NULL (PERCENT|FIXED)"
        NUMERIC_12_2 value "NOT NULL"
        BOOLEAN active "NOT NULL DEFAULT true"
    }

    orders {
        BIGINT id PK
        VARCHAR reference UK "NOT NULL"
        BIGINT user_id FK "NULLABLE (guest order)"
        VARCHAR customer_name "NOT NULL"
        VARCHAR email "NOT NULL"
        VARCHAR phone "NOT NULL"
        VARCHAR address "NOT NULL"
        NUMERIC_12_2 subtotal "NOT NULL"
        NUMERIC_12_2 discount "NOT NULL DEFAULT 0"
        NUMERIC_12_2 delivery_fee "NOT NULL"
        NUMERIC_12_2 total "NOT NULL"
        VARCHAR coupon_code "NULLABLE snapshot"
        VARCHAR payment_method "NOT NULL DEFAULT SIMULATED"
        VARCHAR status "NOT NULL (PENDING|CONFIRMED|SHIPPING|COMPLETED|CANCELLED)"
        TIMESTAMP created_at "NOT NULL"
    }

    order_items {
        BIGINT id PK
        BIGINT order_id FK "NOT NULL"
        BIGINT product_id FK "NULLABLE"
        VARCHAR product_name "NOT NULL snapshot"
        NUMERIC_12_2 unit_price "NOT NULL snapshot"
        INT quantity "NOT NULL"
        NUMERIC_12_2 line_total "NOT NULL snapshot"
    }
```

## Table Summary & Rules

| Table | Java Entity | Key Constraints & Notes |
| --- | --- | --- |
| `users` | `User` | `email` unique; `role` enum (`CUSTOMER`, `ADMIN`); `active` disables login via `CustomUserDetailsService`. |
| `categories` | `Category` | `slug` unique; delete blocked if referenced by any `products` row. |
| `products` | `Product` | `slug` unique; `guestPrice >= memberPrice >= 0`; `stock >= 0`; `status` enum (`ACTIVE`, `HIDDEN`). |
| `coupons` | `Coupon` | `code` unique (store uppercase); `type` enum (`PERCENT`, `FIXED`); `active` toggles usability. |
| `orders` | `Order` | `user_id` nullable for guest checkout; `reference` unique (`TT-YYYYMMDD-XXXX`); `couponCode` stored as string snapshot; `items` uses `CascadeType.ALL` + `orphanRemoval = true`. |
| `order_items` | `OrderItem` | Snapshots `productName`, `unitPrice`, `lineTotal` at checkout so future product/price edits do not mutate historical orders. |

## Notes on Clothing Sizes (`S` / `M` / `L` / `XL`)

Current entities model shared product stock (`Product.stock`) without a separate size column. To support size selection on the product detail page with minimal complexity (ponytail rule):

- **Recommended for CP2 (minimal delta):**
  1. Add `selectedSize` (`VARCHAR(10)`, e.g. `"M"`, default `"M"`) to `OrderItem`.
  2. Optionally add `sizes` (`VARCHAR(50)`, default `"S,M,L,XL"`) to `Product` if some items (e.g. accessories) are `"FREE"`.
  3. Update `CartService` map key from `Long productId` to a small record `CartItemKey(Long productId, String size)` so buying size `M` and size `L` of the same tee are distinct cart lines while both validate against `Product.stock`.
- **Deferred (only if per-size inventory is explicitly needed):**
  - Introduce `product_variants(id, product_id, size, stock)`. Not required unless grading/demo demands separate stock per size.
