ALTER TABLE users ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now();

CREATE TABLE addresses (
  id BIGINT GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_addresses PRIMARY KEY,
  user_id BIGINT NOT NULL CONSTRAINT fk_addresses_user REFERENCES users(id),
  recipient_name VARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  address_line VARCHAR(500) NOT NULL
);
CREATE INDEX ix_addresses_user ON addresses(user_id);

CREATE TABLE cart_items (
  user_id BIGINT NOT NULL CONSTRAINT fk_cart_user REFERENCES users(id),
  product_id BIGINT NOT NULL CONSTRAINT fk_cart_product REFERENCES products(id),
  quantity INT NOT NULL CONSTRAINT ck_cart_quantity CHECK (quantity BETWEEN 1 AND 99),
  CONSTRAINT pk_cart_items PRIMARY KEY (user_id, product_id)
);

-- Dùng để giới hạn dò mật khẩu theo tài khoản và IP
CREATE TABLE login_attempts (
  id BIGINT GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_login_attempts PRIMARY KEY,
  login VARCHAR(254) NOT NULL,
  client_ip VARCHAR(45) NOT NULL,
  succeeded BOOLEAN NOT NULL,
  attempted_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_login_attempts_login ON login_attempts(lower(login), attempted_at);
CREATE INDEX ix_login_attempts_ip ON login_attempts(client_ip, attempted_at);
