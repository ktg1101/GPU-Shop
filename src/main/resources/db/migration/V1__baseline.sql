CREATE TABLE users (
  id BIGINT IDENTITY PRIMARY KEY,
  username NVARCHAR(50) NOT NULL UNIQUE,
  email NVARCHAR(254) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER' CHECK (role IN ('CUSTOMER','ADMIN')),
  active BIT NOT NULL DEFAULT 1
);
CREATE TABLE products (
  id BIGINT IDENTITY PRIMARY KEY,
  sku VARCHAR(50) NOT NULL UNIQUE,
  name NVARCHAR(200) NOT NULL,
  price DECIMAL(19,0) NOT NULL CHECK (price >= 0),
  active BIT NOT NULL DEFAULT 1
);
CREATE TABLE inventory (
  product_id BIGINT PRIMARY KEY REFERENCES products(id),
  on_hand INT NOT NULL,
  reserved INT NOT NULL DEFAULT 0,
  CHECK (reserved >= 0 AND reserved <= on_hand)
);
CREATE TABLE orders (
  id BIGINT IDENTITY PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  status VARCHAR(20) NOT NULL CHECK (status IN
    ('PENDING_PAYMENT','CONFIRMED','PAID','PACKING','SHIPPED','COMPLETED','CANCELLED')),
  total DECIMAL(19,0) NOT NULL CHECK (total >= 0),
  shipping_address NVARCHAR(500) NOT NULL,
  idempotency_key VARCHAR(64) NOT NULL UNIQUE,
  created_at DATETIME2 NOT NULL DEFAULT SYSUTCDATETIME()
);
CREATE TABLE order_items (
  order_id BIGINT NOT NULL REFERENCES orders(id),
  product_id BIGINT NOT NULL REFERENCES products(id),
  sku VARCHAR(50) NOT NULL,
  product_name NVARCHAR(200) NOT NULL,
  unit_price DECIMAL(19,0) NOT NULL CHECK (unit_price >= 0),
  quantity INT NOT NULL CHECK (quantity > 0),
  PRIMARY KEY (order_id, product_id)
);
CREATE INDEX ix_orders_user ON orders(user_id);
