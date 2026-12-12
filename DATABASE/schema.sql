-- TripleT E-Commerce PostgreSQL 16 Schema (Checkpoint 02)
-- Matches JPA entities in CODE/src/main/java/com/triplet/shop/entity/

CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    phone       VARCHAR(255),
    address     VARCHAR(255),
    role        VARCHAR(255) NOT NULL DEFAULT 'CUSTOMER',
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_users_role CHECK (role IN ('CUSTOMER', 'ADMIN'))
);

CREATE TABLE IF NOT EXISTS categories (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    slug        VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS products (
    id           BIGSERIAL PRIMARY KEY,
    category_id  BIGINT REFERENCES categories (id),
    name         VARCHAR(255)   NOT NULL,
    slug         VARCHAR(255)   NOT NULL UNIQUE,
    description  TEXT,
    image_path   VARCHAR(255),
    guest_price  NUMERIC(12, 2) NOT NULL,
    member_price NUMERIC(12, 2) NOT NULL,
    stock        INTEGER        NOT NULL DEFAULT 0,
    sizes        VARCHAR(50)    DEFAULT 'S,M,L,XL',
    status       VARCHAR(255)   NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT chk_products_prices CHECK (guest_price >= 0 AND member_price >= 0),
    CONSTRAINT chk_products_stock  CHECK (stock >= 0),
    CONSTRAINT chk_products_status CHECK (status IN ('ACTIVE', 'HIDDEN'))
);

CREATE TABLE IF NOT EXISTS coupons (
    id          BIGSERIAL PRIMARY KEY,
    code        VARCHAR(255)   NOT NULL UNIQUE,
    type        VARCHAR(255)   NOT NULL,
    value       NUMERIC(12, 2) NOT NULL,
    active      BOOLEAN        NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_coupons_type  CHECK (type IN ('PERCENT', 'FIXED')),
    CONSTRAINT chk_coupons_value CHECK (value >= 0)
);

CREATE TABLE IF NOT EXISTS orders (
    id             BIGSERIAL PRIMARY KEY,
    reference      VARCHAR(255)   NOT NULL UNIQUE,
    user_id        BIGINT REFERENCES users (id),
    customer_name  VARCHAR(255)   NOT NULL,
    email          VARCHAR(255)   NOT NULL,
    phone          VARCHAR(255)   NOT NULL,
    address        VARCHAR(500)   NOT NULL,
    subtotal       NUMERIC(12, 2) NOT NULL,
    discount       NUMERIC(12, 2) NOT NULL DEFAULT 0,
    delivery_fee   NUMERIC(12, 2) NOT NULL,
    total          NUMERIC(12, 2) NOT NULL,
    coupon_code    VARCHAR(255),
    payment_method VARCHAR(255)   NOT NULL DEFAULT 'SIMULATED',
    status         VARCHAR(255)   NOT NULL DEFAULT 'PENDING',
    created_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_orders_status CHECK (status IN ('PENDING', 'CONFIRMED', 'SHIPPING', 'COMPLETED', 'CANCELLED'))
);

CREATE TABLE IF NOT EXISTS order_items (
    id            BIGSERIAL PRIMARY KEY,
    order_id      BIGINT         NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id    BIGINT REFERENCES products (id),
    product_name  VARCHAR(255)   NOT NULL,
    selected_size VARCHAR(10)    DEFAULT 'M',
    unit_price    NUMERIC(12, 2) NOT NULL,
    quantity      INTEGER        NOT NULL,
    line_total    NUMERIC(12, 2) NOT NULL,
    CONSTRAINT chk_order_items_qty CHECK (quantity > 0)
);

CREATE INDEX IF NOT EXISTS idx_products_category_id ON products (category_id);
CREATE INDEX IF NOT EXISTS idx_products_status      ON products (status);
CREATE INDEX IF NOT EXISTS idx_orders_user_id       ON orders (user_id);
CREATE INDEX IF NOT EXISTS idx_orders_status        ON orders (status);
CREATE INDEX IF NOT EXISTS idx_orders_created_at    ON orders (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items (order_id);
CREATE INDEX IF NOT EXISTS idx_order_items_prod_id  ON order_items (product_id);
