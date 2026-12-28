-- Giả định bảng orders chưa có dữ liệu.
ALTER TABLE orders
  ADD COLUMN recipient_name VARCHAR(100) NOT NULL,
  ADD COLUMN recipient_phone VARCHAR(20) NOT NULL,
  ADD COLUMN payment_method VARCHAR(10) NOT NULL CONSTRAINT ck_orders_method CHECK (payment_method IN ('COD','VNPAY')),
  ADD COLUMN version INT NOT NULL DEFAULT 0,
  ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  DROP CONSTRAINT orders_status_check,
  ADD CONSTRAINT ck_orders_status CHECK (status IN
    ('PENDING_PAYMENT','CONFIRMED','PAID','PACKING','SHIPPED','COMPLETED','CANCELLED','RETURNED')),
  -- Khóa chống trùng theo từng người dùng, không phải toàn hệ thống
  DROP CONSTRAINT orders_idempotency_key_key,
  ADD CONSTRAINT uq_orders_user_key UNIQUE (user_id, idempotency_key);
CREATE INDEX ix_orders_status_created ON orders(status, created_at);
CREATE INDEX ix_order_items_product ON order_items(product_id);

CREATE TABLE payments (
  id BIGINT GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_payments PRIMARY KEY,
  order_id BIGINT NOT NULL CONSTRAINT fk_payments_order REFERENCES orders(id),
  method VARCHAR(10) NOT NULL CONSTRAINT ck_payments_method CHECK (method IN ('COD','VNPAY')),
  amount DECIMAL(19,0) NOT NULL CONSTRAINT ck_payments_amount CHECK (amount > 0),
  status VARCHAR(10) NOT NULL CONSTRAINT ck_payments_status CHECK (status IN ('PENDING','SUCCESS','FAILED','REFUNDED')),
  provider_txn_id VARCHAR(100),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_payments_order ON payments(order_id);
CREATE UNIQUE INDEX uq_payments_txn ON payments(provider_txn_id) WHERE provider_txn_id IS NOT NULL;
-- Mỗi đơn chỉ ghi nhận thu tiền thành công một lần
CREATE UNIQUE INDEX uq_payments_success ON payments(order_id) WHERE status = 'SUCCESS';

CREATE TABLE order_status_history (
  id BIGINT GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_order_history PRIMARY KEY,
  order_id BIGINT NOT NULL CONSTRAINT fk_history_order REFERENCES orders(id),
  from_status VARCHAR(20),
  to_status VARCHAR(20) NOT NULL,
  changed_by BIGINT CONSTRAINT fk_history_user REFERENCES users(id),
  changed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_history_order ON order_status_history(order_id);

CREATE TABLE stock_movements (
  id BIGINT GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_stock_movements PRIMARY KEY,
  product_id BIGINT NOT NULL CONSTRAINT fk_movements_product REFERENCES products(id),
  delta INT NOT NULL,
  reason VARCHAR(10) NOT NULL CONSTRAINT ck_movements_reason CHECK (reason IN ('IMPORT','SALE','RETURN','ADJUST')),
  order_id BIGINT CONSTRAINT fk_movements_order REFERENCES orders(id),
  created_by BIGINT CONSTRAINT fk_movements_user REFERENCES users(id),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CONSTRAINT ck_movements_delta CHECK (
    (reason IN ('IMPORT','RETURN') AND delta > 0) OR (reason = 'SALE' AND delta < 0)
    OR (reason = 'ADJUST' AND delta <> 0))
);
CREATE INDEX ix_movements_product ON stock_movements(product_id, created_at);

-- Sổ kho và lịch sử đơn chỉ được thêm, ứng dụng không được sửa hay xóa
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'gpushop_app') THEN
    REVOKE UPDATE, DELETE ON stock_movements, order_status_history FROM gpushop_app;
  END IF;
END $$;
