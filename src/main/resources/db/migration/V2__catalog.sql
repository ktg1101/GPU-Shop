-- Danh mục GPU. Giả định bảng products chưa có dữ liệu (ứng dụng chưa từng ghi).
CREATE TABLE chip_vendors (
  id INT GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_chip_vendors PRIMARY KEY,
  name VARCHAR(50) NOT NULL CONSTRAINT uq_chip_vendors_name UNIQUE
);
INSERT INTO chip_vendors (name) VALUES ('NVIDIA'), ('AMD');

CREATE TABLE gpu_chips (
  id INT GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_gpu_chips PRIMARY KEY,
  vendor_id INT NOT NULL CONSTRAINT fk_gpu_chips_vendor REFERENCES chip_vendors(id),
  model VARCHAR(100) NOT NULL,
  architecture VARCHAR(50) NOT NULL,
  CONSTRAINT uq_gpu_chips_model UNIQUE (vendor_id, model)
);

CREATE TABLE brands (
  id INT GENERATED ALWAYS AS IDENTITY CONSTRAINT pk_brands PRIMARY KEY,
  name VARCHAR(100) NOT NULL CONSTRAINT uq_brands_name UNIQUE
);

ALTER TABLE products
  ADD COLUMN chip_id INT NOT NULL CONSTRAINT fk_products_chip REFERENCES gpu_chips(id),
  ADD COLUMN brand_id INT NOT NULL CONSTRAINT fk_products_brand REFERENCES brands(id),
  ADD COLUMN warranty_months INT NOT NULL CONSTRAINT ck_products_warranty CHECK (warranty_months >= 0),
  ADD COLUMN version INT NOT NULL DEFAULT 0,
  ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  ADD COLUMN updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  ADD CONSTRAINT ck_products_price_positive CHECK (price > 0);
CREATE INDEX ix_products_chip ON products(chip_id);
CREATE INDEX ix_products_brand ON products(brand_id);

CREATE TABLE gpu_specs (
  product_id BIGINT CONSTRAINT pk_gpu_specs PRIMARY KEY
    CONSTRAINT fk_gpu_specs_product REFERENCES products(id),
  vram_gb INT NOT NULL CONSTRAINT ck_gpu_specs_vram CHECK (vram_gb > 0),
  memory_type VARCHAR(10) NOT NULL,
  bus_width_bit INT NOT NULL CONSTRAINT ck_gpu_specs_bus CHECK (bus_width_bit > 0),
  tdp_w INT NOT NULL CONSTRAINT ck_gpu_specs_tdp CHECK (tdp_w > 0),
  psu_min_w INT NOT NULL CONSTRAINT ck_gpu_specs_psu CHECK (psu_min_w > 0),
  length_mm INT NOT NULL CONSTRAINT ck_gpu_specs_length CHECK (length_mm > 0),
  slot_width NUMERIC(3,1) NOT NULL CONSTRAINT ck_gpu_specs_slot CHECK (slot_width > 0)
);

CREATE TABLE product_ports (
  product_id BIGINT NOT NULL CONSTRAINT fk_ports_product REFERENCES products(id),
  port_type VARCHAR(20) NOT NULL,
  quantity INT NOT NULL CONSTRAINT ck_ports_quantity CHECK (quantity > 0),
  CONSTRAINT pk_product_ports PRIMARY KEY (product_id, port_type)
);

CREATE TABLE product_power_connectors (
  product_id BIGINT NOT NULL CONSTRAINT fk_power_product REFERENCES products(id),
  connector_type VARCHAR(20) NOT NULL,
  quantity INT NOT NULL CONSTRAINT ck_power_quantity CHECK (quantity > 0),
  CONSTRAINT pk_product_power PRIMARY KEY (product_id, connector_type)
);

CREATE TABLE product_images (
  product_id BIGINT NOT NULL CONSTRAINT fk_images_product REFERENCES products(id),
  position INT NOT NULL CONSTRAINT ck_images_position CHECK (position > 0),
  url VARCHAR(500) NOT NULL,
  CONSTRAINT pk_product_images PRIMARY KEY (product_id, position)
);
