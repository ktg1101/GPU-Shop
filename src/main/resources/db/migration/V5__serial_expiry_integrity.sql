-- Đơn vị serial theo từng card và hạn giữ chỗ thanh toán
CREATE TABLE serial_units (
  serial_no VARCHAR(100) CONSTRAINT pk_serial_units PRIMARY KEY,
  product_id BIGINT NOT NULL CONSTRAINT fk_serial_product REFERENCES products(id),
  order_id BIGINT,
  status VARCHAR(10) NOT NULL CONSTRAINT ck_serial_units_status CHECK (status IN ('IN_STOCK','SOLD','RETURNED','DEFECTIVE')),
  CONSTRAINT fk_serial_order_item FOREIGN KEY (order_id, product_id)
    REFERENCES order_items(order_id, product_id),
  CONSTRAINT ck_serial_sold CHECK (status <> 'SOLD' OR order_id IS NOT NULL)
);
CREATE INDEX ix_serial_order ON serial_units(order_id, product_id);
CREATE INDEX ix_serial_product ON serial_units(product_id, status);

ALTER TABLE orders ADD COLUMN expires_at TIMESTAMPTZ;
CREATE INDEX ix_orders_pending_expiry ON orders(expires_at) WHERE status = 'PENDING_PAYMENT';

-- Mỗi dòng bán hàng chỉ ghi một lần và phải gắn với đơn
CREATE UNIQUE INDEX uq_movements_sale ON stock_movements(order_id, product_id) WHERE reason = 'SALE';
ALTER TABLE stock_movements
  ADD CONSTRAINT ck_movements_sale_order CHECK (reason <> 'SALE' OR order_id IS NOT NULL);

-- Đồng bộ kiểu BIGINT cho danh mục chip/hãng
ALTER TABLE products
  DROP CONSTRAINT fk_products_chip,
  DROP CONSTRAINT fk_products_brand;
ALTER TABLE gpu_chips
  DROP CONSTRAINT fk_gpu_chips_vendor;

ALTER TABLE chip_vendors ALTER COLUMN id TYPE BIGINT;
ALTER TABLE gpu_chips ALTER COLUMN id TYPE BIGINT, ALTER COLUMN vendor_id TYPE BIGINT;
ALTER TABLE brands ALTER COLUMN id TYPE BIGINT;
ALTER TABLE products ALTER COLUMN chip_id TYPE BIGINT, ALTER COLUMN brand_id TYPE BIGINT;

ALTER SEQUENCE chip_vendors_id_seq AS BIGINT;
ALTER SEQUENCE gpu_chips_id_seq AS BIGINT;
ALTER SEQUENCE brands_id_seq AS BIGINT;

ALTER TABLE gpu_chips
  ADD CONSTRAINT fk_gpu_chips_vendor FOREIGN KEY (vendor_id) REFERENCES chip_vendors(id);
ALTER TABLE products
  ADD CONSTRAINT fk_products_chip FOREIGN KEY (chip_id) REFERENCES gpu_chips(id),
  ADD CONSTRAINT fk_products_brand FOREIGN KEY (brand_id) REFERENCES brands(id);

ALTER TABLE cart_items
  ADD COLUMN added_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT now();

-- Phân quyền: reader chỉ đọc; app chỉ xoá được giỏ hàng và địa chỉ
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'gpushop_reader') THEN
    GRANT SELECT ON ALL TABLES IN SCHEMA public TO gpushop_reader;
    GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO gpushop_reader;
    ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public
      GRANT SELECT ON TABLES TO gpushop_reader;
    ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public
      GRANT USAGE, SELECT ON SEQUENCES TO gpushop_reader;
  END IF;

  IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'gpushop_app') THEN
    REVOKE DELETE ON ALL TABLES IN SCHEMA public FROM gpushop_app;
    GRANT DELETE ON cart_items, addresses TO gpushop_app;
    REVOKE UPDATE, DELETE ON order_status_history, stock_movements, login_attempts FROM gpushop_app;
  END IF;
END $$;
