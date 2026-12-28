# GPU-Shop: phân tích và thiết kế database

> **Lưu ý:** viết khi dự án còn dùng SQL Server. Nay dùng PostgreSQL; schema hiện hành nằm ở `src/main/resources/db/migration`.

Ngày 27/12/2026 · Cơ sở: nhánh `main`, commit `76e4e8f` · SQL Server 2022

**Kết luận:** `V1__baseline.sql` là nền tốt cho giữ hàng và đặt đơn, nhưng **chưa đủ để bán GPU**. Chưa lưu được hãng chip (NVIDIA, AMD), thông số card, thanh toán, serial hay lịch sử kho.

**Phạm vi kiểm chứng:** đọc mã (phân tích tĩnh). Chưa chạy SQL ở mục 5 trên SQL Server.

## 1. Hiện trạng

| Thành phần | Có gì |
| --- | --- |
| Bảng | `users`, `products`, `inventory`, `orders`, `order_items` |
| Mã truy cập dữ liệu | `TransactionManager`, `InventoryRepository.reserve()` |
| Kết nối | Chưa có DataSource, chưa có driver `mssql-jdbc` trong `pom.xml` |
| Migration | Flyway qua `compose.yaml` và CI |

**Điểm đúng nên giữ:**

- Tiền dùng `DECIMAL(19,0)`, thời gian dùng UTC.
- `order_items` lưu lại SKU, tên và giá lúc mua; không cascade.
- `reserve()` trừ kho bằng một câu `UPDATE` có điều kiện, không bán quá số lượng.
- `CHECK (reserved >= 0 AND reserved <= on_hand)` đã bảo đảm `on_hand >= 0`.

## 2. Lỗi và thiếu sót thiết kế

Mức: **Cao** = chặn chức năng hoặc làm sai tiền, kho. **TB** = gây lỗi khi vận hành. **Thấp** = nên sửa.

| ID | Mức | Vấn đề | Hậu quả | Cách sửa |
| --- | --- | --- | --- | --- |
| DB-01 | Cao | `products` không có hãng chip, model chip, hãng card, thông số | Không lọc được NVIDIA/AMD, VRAM, công suất nguồn | Thêm `chip_vendors`, `gpu_chips`, `brands`, `gpu_specs` |
| DB-02 | Cao | Không có bảng `payments`, `orders` không có phương thức thanh toán | Không phân biệt COD với online; callback lặp bị ghi hai lần | Thêm `payments` và `payment_method` |
| DB-03 | Cao | Không có serial | Không bảo hành, đổi trả theo từng card được | Thêm `serial_units` |
| DB-04 | TB | Không có sổ kho | Lệch `on_hand` thì không truy được nguyên nhân | Thêm `stock_movements` |
| DB-05 | TB | Đơn chờ thanh toán không có hạn | Hàng bị giữ chỗ không rõ đến bao giờ | Thêm `expires_at` và job hủy đơn |
| DB-06 | TB | Không có lịch sử trạng thái; `CHECK` chỉ kiểm giá trị | Có thể nhảy `CANCELLED` sang `SHIPPED` | Service kiểm soát chuyển trạng thái, ghi `order_status_history` |
| DB-07 | TB | Đơn không có tên và số điện thoại người nhận | Không giao được hàng | Thêm cột snapshot |
| DB-08 | TB | `products` có thể không có dòng `inventory` | `reserve()` trả `false` dù sản phẩm mới tạo | Tạo hai dòng trong cùng transaction |
| DB-09 | TB | Không có giỏ hàng, địa chỉ, ảnh | Chưa làm được luồng mua | Thêm các bảng tương ứng |
| DB-10 | TB | `orders.total` không được đối chiếu với `order_items` | Tổng tiền có thể sai mà không ai biết | Tính trong service, đối soát định kỳ (mục 7) |
| DB-11 | Thấp | `price >= 0` cho phép sản phẩm 0 đồng | Bán nhầm giá 0 | `CHECK (price > 0)` |
| DB-12 | Thấp | Thiếu `created_at`, `updated_at`, `rowversion` | Hai admin sửa cùng lúc, người sau ghi đè người trước | Thêm cột, kiểm tra `rowversion` khi sửa |
| DB-13 | Thấp | Thiếu chỉ mục `order_items(product_id)`, `orders(status, created_at)` | Báo cáo và job hủy đơn phải quét bảng | Thêm chỉ mục |

## 3. Lỗ hổng bảo mật liên quan database

| ID | Mức | Lỗ hổng | Cách sửa |
| --- | --- | --- | --- |
| SEC-01 | Cao | Flyway chạy bằng `sa`; chưa định nghĩa tài khoản riêng cho ứng dụng | Tách `gpushop_migrator` (DDL) và `gpushop_app` (DML) trước khi nối DataSource |
| SEC-02 | TB | `idempotency_key` duy nhất trên toàn hệ thống | Người dùng khác gửi trùng khóa sẽ bị lỗi; nếu code tra đơn chỉ theo khóa thì lộ đơn. Đổi thành `UNIQUE (user_id, idempotency_key)` |
| SEC-03 | Thấp | `trustServerCertificate=true` trong `compose.yaml` | Chỉ dùng cho dev; production dùng chứng chỉ hợp lệ |

Không thấy mật khẩu viết cứng trong repo, và câu SQL trong `InventoryRepository` dùng tham số.

## 4. Sai quy tắc database

| ID | Quy tắc | Vi phạm | Cách sửa |
| --- | --- | --- | --- |
| R-01 | Đặt tên ràng buộc | `PK`, `FK`, `UNIQUE`, `CHECK` trong V1 đều để SQL Server tự đặt tên, khác nhau giữa các môi trường | Đặt tên `pk_`, `fk_`, `uq_`, `ck_` từ V2 |
| R-02 | 1NF (mỗi ô một giá trị) | Thiết kế sơ bộ để `ports`, `power_connector` là một cột | Tách `product_ports`, `product_power_connectors` |
| R-03 | 3NF (không lặp dữ liệu phụ thuộc) | Thiết kế sơ bộ lưu `vendor` dạng chữ trong `gpu_chips` | Tách `chip_vendors` |
| R-04 | Khóa ngoại phải khớp khóa chính | Thiết kế sơ bộ cho `serial_units.order_item_id`, nhưng `order_items` dùng khóa ghép và không có cột này | Dùng khóa ngoại ghép `(order_id, product_id)` |

"Thiết kế sơ bộ" là mục 12.4 của [GPUShop-review-and-design.md](GPUShop-review-and-design.md). `orders.total` và các cột snapshot là phi chuẩn hóa **có chủ đích**, không phải lỗi.

## 5. Thiết kế đề xuất

### 5.1. Sơ đồ quan hệ

```mermaid
erDiagram
    chip_vendors ||--o{ gpu_chips : makes
    gpu_chips ||--o{ products : used_in
    brands ||--o{ products : builds
    products ||--o| gpu_specs : has
    products ||--o{ product_ports : has
    products ||--o{ product_power_connectors : needs
    products ||--o{ product_images : has
    products ||--|| inventory : stocked
    products ||--o{ stock_movements : logs
    products ||--o{ serial_units : units
    users ||--o{ addresses : owns
    users ||--o{ cart_items : keeps
    products ||--o{ cart_items : in
    users ||--o{ orders : places
    orders ||--|{ order_items : contains
    products ||--o{ order_items : sold_as
    order_items |o--o{ serial_units : assigned
    orders ||--o{ payments : paid_by
    orders ||--o{ order_status_history : tracks
```

Hãng chip (`chip_vendors`: NVIDIA, AMD) khác hãng làm card (`brands`: ASUS, MSI, Gigabyte).

### 5.2. Migration V2 (bản đề xuất)

Giả định các bảng V1 **chưa có dữ liệu**, vì V2 thêm cột `NOT NULL`. Chưa đưa vào `db/migration` để Flyway không tự chạy.

```sql
CREATE TABLE chip_vendors (
  id INT IDENTITY CONSTRAINT pk_chip_vendors PRIMARY KEY,
  name NVARCHAR(50) NOT NULL CONSTRAINT uq_chip_vendors_name UNIQUE
);
INSERT INTO chip_vendors (name) VALUES (N'NVIDIA'), (N'AMD');

CREATE TABLE gpu_chips (
  id INT IDENTITY CONSTRAINT pk_gpu_chips PRIMARY KEY,
  vendor_id INT NOT NULL CONSTRAINT fk_gpu_chips_vendor REFERENCES chip_vendors(id),
  model NVARCHAR(100) NOT NULL,
  architecture NVARCHAR(50) NOT NULL,
  CONSTRAINT uq_gpu_chips_model UNIQUE (vendor_id, model)
);

CREATE TABLE brands (
  id INT IDENTITY CONSTRAINT pk_brands PRIMARY KEY,
  name NVARCHAR(100) NOT NULL CONSTRAINT uq_brands_name UNIQUE
);

ALTER TABLE products ADD
  chip_id INT NOT NULL CONSTRAINT fk_products_chip REFERENCES gpu_chips(id),
  brand_id INT NOT NULL CONSTRAINT fk_products_brand REFERENCES brands(id),
  warranty_months INT NOT NULL CONSTRAINT ck_products_warranty CHECK (warranty_months >= 0),
  created_at DATETIME2 NOT NULL CONSTRAINT df_products_created DEFAULT SYSUTCDATETIME(),
  updated_at DATETIME2 NOT NULL CONSTRAINT df_products_updated DEFAULT SYSUTCDATETIME(),
  row_version ROWVERSION,
  CONSTRAINT ck_products_price_positive CHECK (price > 0);
GO
CREATE INDEX ix_products_chip ON products(chip_id);
CREATE INDEX ix_products_brand ON products(brand_id);

CREATE TABLE gpu_specs (
  product_id BIGINT CONSTRAINT pk_gpu_specs PRIMARY KEY
    CONSTRAINT fk_gpu_specs_product REFERENCES products(id),
  vram_gb INT NOT NULL CONSTRAINT ck_gpu_specs_vram_gb CHECK (vram_gb > 0),
  memory_type VARCHAR(10) NOT NULL,
  bus_width_bit INT NOT NULL CONSTRAINT ck_gpu_specs_bus_width_bit CHECK (bus_width_bit > 0),
  tdp_w INT NOT NULL CONSTRAINT ck_gpu_specs_tdp_w CHECK (tdp_w > 0),
  psu_min_w INT NOT NULL CONSTRAINT ck_gpu_specs_psu_min_w CHECK (psu_min_w > 0),
  length_mm INT NOT NULL CONSTRAINT ck_gpu_specs_length_mm CHECK (length_mm > 0),
  slot_width DECIMAL(3,1) NOT NULL CONSTRAINT ck_gpu_specs_slot_width CHECK (slot_width > 0)
);

CREATE TABLE product_ports (
  product_id BIGINT NOT NULL CONSTRAINT fk_ports_product REFERENCES products(id),
  port_type VARCHAR(20) NOT NULL,
  quantity INT NOT NULL CONSTRAINT ck_product_ports_quantity CHECK (quantity > 0),
  CONSTRAINT pk_product_ports PRIMARY KEY (product_id, port_type)
);

CREATE TABLE product_power_connectors (
  product_id BIGINT NOT NULL CONSTRAINT fk_power_product REFERENCES products(id),
  connector_type VARCHAR(20) NOT NULL,
  quantity INT NOT NULL CONSTRAINT ck_product_power_connectors_quantity CHECK (quantity > 0),
  CONSTRAINT pk_product_power PRIMARY KEY (product_id, connector_type)
);

CREATE TABLE product_images (
  product_id BIGINT NOT NULL CONSTRAINT fk_images_product REFERENCES products(id),
  position INT NOT NULL CONSTRAINT ck_product_images_position CHECK (position > 0),
  url NVARCHAR(500) NOT NULL,
  CONSTRAINT pk_product_images PRIMARY KEY (product_id, position)
);

CREATE TABLE addresses (
  id BIGINT IDENTITY CONSTRAINT pk_addresses PRIMARY KEY,
  user_id BIGINT NOT NULL CONSTRAINT fk_addresses_user REFERENCES users(id),
  recipient_name NVARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  address_line NVARCHAR(500) NOT NULL
);
CREATE INDEX ix_addresses_user ON addresses(user_id);

CREATE TABLE cart_items (
  user_id BIGINT NOT NULL CONSTRAINT fk_cart_user REFERENCES users(id),
  product_id BIGINT NOT NULL CONSTRAINT fk_cart_product REFERENCES products(id),
  quantity INT NOT NULL CONSTRAINT ck_cart_quantity CHECK (quantity > 0),
  CONSTRAINT pk_cart_items PRIMARY KEY (user_id, product_id)
);

-- orders: bỏ UNIQUE tên tự sinh trên idempotency_key
DECLARE @name sysname = (
  SELECT kc.name FROM sys.key_constraints kc
  JOIN sys.index_columns ic ON ic.object_id = kc.parent_object_id AND ic.index_id = kc.unique_index_id
  JOIN sys.columns c ON c.object_id = ic.object_id AND c.column_id = ic.column_id
  WHERE kc.parent_object_id = OBJECT_ID('dbo.orders') AND kc.type = 'UQ' AND c.name = 'idempotency_key');
DECLARE @sql NVARCHAR(400) = N'ALTER TABLE dbo.orders DROP CONSTRAINT ' + QUOTENAME(@name);
EXEC sys.sp_executesql @sql;

ALTER TABLE orders ADD
  recipient_name NVARCHAR(100) NOT NULL,
  recipient_phone VARCHAR(20) NOT NULL,
  payment_method VARCHAR(10) NOT NULL CONSTRAINT ck_orders_method CHECK (payment_method IN ('COD','VNPAY')),
  expires_at DATETIME2 NULL,
  row_version ROWVERSION,
  CONSTRAINT uq_orders_user_key UNIQUE (user_id, idempotency_key);
GO
CREATE INDEX ix_orders_status_created ON orders(status, created_at);
CREATE INDEX ix_order_items_product ON order_items(product_id);

CREATE TABLE payments (
  id BIGINT IDENTITY CONSTRAINT pk_payments PRIMARY KEY,
  order_id BIGINT NOT NULL CONSTRAINT fk_payments_order REFERENCES orders(id),
  amount DECIMAL(19,0) NOT NULL CONSTRAINT ck_payments_amount CHECK (amount > 0),
  status VARCHAR(10) NOT NULL CONSTRAINT ck_payments_status CHECK (status IN ('PENDING','SUCCESS','FAILED','REFUNDED')),
  provider_txn_id VARCHAR(100) NULL,
  created_at DATETIME2 NOT NULL CONSTRAINT df_payments_created_at DEFAULT SYSUTCDATETIME()
);
CREATE INDEX ix_payments_order ON payments(order_id);
-- chỉ duy nhất khi có mã giao dịch (COD để NULL)
CREATE UNIQUE INDEX uq_payments_txn ON payments(provider_txn_id) WHERE provider_txn_id IS NOT NULL;

CREATE TABLE order_status_history (
  id BIGINT IDENTITY CONSTRAINT pk_order_history PRIMARY KEY,
  order_id BIGINT NOT NULL CONSTRAINT fk_history_order REFERENCES orders(id),
  from_status VARCHAR(20) NULL,
  to_status VARCHAR(20) NOT NULL,
  changed_by BIGINT NULL CONSTRAINT fk_history_user REFERENCES users(id),
  changed_at DATETIME2 NOT NULL CONSTRAINT df_order_status_history_changed_at DEFAULT SYSUTCDATETIME()
);
CREATE INDEX ix_history_order ON order_status_history(order_id);

CREATE TABLE serial_units (
  serial_no VARCHAR(100) CONSTRAINT pk_serial_units PRIMARY KEY,
  product_id BIGINT NOT NULL CONSTRAINT fk_serial_product REFERENCES products(id),
  order_id BIGINT NULL,
  status VARCHAR(10) NOT NULL CONSTRAINT ck_serial_units_status CHECK (status IN ('IN_STOCK','SOLD','RETURNED','DEFECTIVE')),
  CONSTRAINT fk_serial_order_item FOREIGN KEY (order_id, product_id)
    REFERENCES order_items(order_id, product_id),
  CONSTRAINT ck_serial_sold CHECK (status <> 'SOLD' OR order_id IS NOT NULL)
);
CREATE INDEX ix_serial_order ON serial_units(order_id, product_id);
CREATE INDEX ix_serial_product ON serial_units(product_id, status);

CREATE TABLE stock_movements (
  id BIGINT IDENTITY CONSTRAINT pk_stock_movements PRIMARY KEY,
  product_id BIGINT NOT NULL CONSTRAINT fk_movements_product REFERENCES products(id),
  delta INT NOT NULL CONSTRAINT ck_stock_movements_delta CHECK (delta <> 0),
  reason VARCHAR(10) NOT NULL CONSTRAINT ck_stock_movements_reason CHECK (reason IN ('IMPORT','SALE','RETURN','ADJUST')),
  order_id BIGINT NULL CONSTRAINT fk_movements_order REFERENCES orders(id),
  created_at DATETIME2 NOT NULL CONSTRAINT df_stock_movements_created_at DEFAULT SYSUTCDATETIME()
);
CREATE INDEX ix_movements_product ON stock_movements(product_id, created_at);
```

## 6. Quy tắc nghiệp vụ tầng service phải giữ

- Tạo sản phẩm: ghi `products`, `gpu_specs`, `inventory` trong một transaction.
- Đặt đơn: giữ chỗ theo thứ tự `product_id` để giảm deadlock; một món thiếu thì rollback cả đơn.
- Xuất kho (`SHIPPED`): giảm `on_hand` và `reserved`, gán đủ serial, ghi `stock_movements`.
- Hủy đơn: chỉ trước `SHIPPED`, trả `reserved`. Đổi trạng thái bằng `UPDATE ... WHERE status = ?` để không trả hai lần.
- Callback thanh toán: kiểm tra chữ ký và số tiền trước khi ghi `payments`.

## 7. Kiểm tra sau khi áp dụng

Chạy Flyway trên database trống, rồi hai câu đối soát sau phải trả về 0 dòng:

```sql
-- Tổng đơn lệch so với chi tiết
SELECT o.id FROM orders o
LEFT JOIN order_items i ON i.order_id = o.id
GROUP BY o.id, o.total
HAVING o.total <> COALESCE(SUM(i.unit_price * i.quantity), 0);

-- Tồn kho lệch so với sổ kho
SELECT v.product_id FROM inventory v
LEFT JOIN stock_movements m ON m.product_id = v.product_id
GROUP BY v.product_id, v.on_hand
HAVING v.on_hand <> COALESCE(SUM(m.delta), 0);
```

Câu đầu giả định `total` chưa gồm phí ship hay giảm giá.

## 8. Cần quyết định

1. Có bán thêm sản phẩm ngoài GPU không? Nếu có, cần thêm `categories`.
2. Phí ship, mã giảm giá: nếu có, thêm cột riêng trong `orders`.
3. Một kho hay nhiều kho? Thiết kế này giả định một kho.
