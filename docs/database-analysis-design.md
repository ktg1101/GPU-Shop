# GPU-Shop: phân tích và thiết kế database (PostgreSQL)

> **Lịch sử:** bản đầu của tài liệu này viết khi dự án còn dùng SQL Server (`ROWVERSION`, `NVARCHAR`, `IDENTITY`). Dự án đã chuyển sang PostgreSQL 17 (`TIMESTAMPTZ`, `BIGINT GENERATED ALWAYS AS IDENTITY`, cột `version INT` thay `ROWVERSION`); nội dung dưới đây là schema thực tế **V1–V6** trong `src/main/resources/db/migration`.

Ngày 31/12/2026 · Cơ sở: `main` sau PR #15 và PR #16 · PostgreSQL 17

**Kết luận:** schema đủ để bán GPU theo luồng COD: danh mục và thông số card, giỏ hàng, đặt đơn giữ chỗ, sổ kho, sổ tiền, lịch sử trạng thái. Serial/bảo hành và thanh toán VNPay để giai đoạn 3.

## 1. Bảng và ràng buộc theo migration

Tiền dùng `DECIMAL(19,0)` (đồng VND, không phần thập phân); thời gian dùng `TIMESTAMPTZ` lưu UTC. `V1` là nền; `V2`–`V6` bổ sung. Migration đã merge là bất biến: mọi thay đổi sau này là file `V7__...` mới.

### 1.1. Danh mục

| Bảng | Cột chính | Ràng buộc / chỉ mục |
| --- | --- | --- |
| `chip_vendors` | `id BIGINT` identity, `name VARCHAR(50)` | `pk_chip_vendors`, `uq_chip_vendors_name`; seed sẵn NVIDIA, AMD |
| `gpu_chips` | `id BIGINT` identity, `vendor_id BIGINT`, `model VARCHAR(100)`, `architecture VARCHAR(50)` | `pk_gpu_chips`, `fk_gpu_chips_vendor`, `uq_gpu_chips_model(vendor_id, model)` |
| `brands` | `id BIGINT` identity, `name VARCHAR(100)` | `pk_brands`, `uq_brands_name` |
| `products` | `id BIGINT` identity, `sku VARCHAR(50)`, `name VARCHAR(200)`, `price DECIMAL(19,0)`, `active`, `chip_id`, `brand_id`, `warranty_months`, `version INT`, `created_at`, `updated_at` | `sku` duy nhất; `ck_products_price_positive` (`price > 0`); `ck_products_warranty` (`warranty_months >= 0`); `fk_products_chip`, `fk_products_brand`; `ix_products_chip`, `ix_products_brand`, `ix_products_active_price(price) WHERE active` (V6) |
| `gpu_specs` | `product_id`, `vram_gb`, `memory_type`, `bus_width_bit`, `tdp_w`, `psu_min_w`, `length_mm`, `slot_width NUMERIC(3,1)` | `pk_gpu_specs`, `fk_gpu_specs_product`; các `CHECK > 0` cho từng thông số |
| `product_ports` | `product_id`, `port_type`, `quantity` | `pk_product_ports(product_id, port_type)`, `fk_ports_product`, `ck_ports_quantity` |
| `product_power_connectors` | `product_id`, `connector_type`, `quantity` | `pk_product_power(product_id, connector_type)`, `fk_power_product`, `ck_power_quantity` |
| `product_images` | `product_id`, `position`, `url VARCHAR(500)` | `pk_product_images(product_id, position)`, `fk_images_product`, `ck_images_position` |

### 1.2. Người dùng, giỏ hàng

| Bảng | Cột chính | Ràng buộc / chỉ mục |
| --- | --- | --- |
| `users` | `id BIGINT` identity, `username VARCHAR(50)`, `email VARCHAR(254)`, `password_hash VARCHAR(255)`, `role VARCHAR(20)` (`CUSTOMER`, `ADMIN`), `active`, `created_at` | `ux_users_username(lower(username))`, `ux_users_email(lower(email))`; `ix_users_role_active(role, created_at) WHERE active` (V6) |
| `addresses` | `id BIGINT` identity, `user_id`, `recipient_name`, `phone`, `address_line` | `pk_addresses`, `fk_addresses_user`, `ix_addresses_user` |
| `cart_items` | `user_id`, `product_id`, `quantity`, `added_at`, `updated_at` | `pk_cart_items(user_id, product_id)`, `fk_cart_user`, `fk_cart_product`, `ck_cart_quantity` (`1..99`) |
| `login_attempts` | `id BIGINT` identity, `login VARCHAR(254)`, `client_ip VARCHAR(45)`, `succeeded`, `attempted_at` | `pk_login_attempts`; `ix_login_attempts_login(lower(login), attempted_at)`, `ix_login_attempts_ip(client_ip, attempted_at)` |

### 1.3. Kho, đơn, tiền

| Bảng | Cột chính | Ràng buộc / chỉ mục |
| --- | --- | --- |
| `inventory` | `product_id`, `on_hand INT`, `reserved INT` | `product_id` PK + FK `products(id)`; `CHECK (reserved >= 0 AND reserved <= on_hand)` cho nên `on_hand` luôn `>= 0` |
| `orders` | `id BIGINT` identity, `user_id`, `status`, `total DECIMAL(19,0)`, `shipping_address`, `idempotency_key`, `created_at`, `recipient_name`, `recipient_phone`, `payment_method` (`COD`, `VNPAY`), `version`, `updated_at`, `expires_at` (V5) | `ck_orders_status` gồm `PENDING_PAYMENT`, `CONFIRMED`, `PAID`, `PACKING`, `SHIPPED`, `COMPLETED`, `CANCELLED`, `RETURNED`; `ck_orders_method`; `uq_orders_user_key(user_id, idempotency_key)`; `ix_orders_user`; `ix_orders_status_created(status, created_at)`; `ix_orders_pending_expiry(expires_at) WHERE status = 'PENDING_PAYMENT'` (V5) |
| `order_items` | `order_id`, `product_id`, `sku`, `product_name`, `unit_price DECIMAL(19,0)`, `quantity INT` | `pk_order_items(order_id, product_id)`, `fk` tới `orders`, `products`; `ck` `unit_price >= 0`, `quantity > 0`; `ix_order_items_product` |
| `payments` | `id BIGINT` identity, `order_id`, `method` (`COD`, `VNPAY`), `amount DECIMAL(19,0)`, `status` (`PENDING`, `SUCCESS`, `FAILED`, `REFUNDED`), `provider_txn_id`, `created_at` | `pk_payments`, `fk_payments_order`, `ck_payments_amount` (`> 0`), `ck_payments_method`, `ck_payments_status`; `ix_payments_order`; `uq_payments_txn(provider_txn_id) WHERE provider_txn_id IS NOT NULL`; `uq_payments_success(order_id) WHERE status = 'SUCCESS'` |
| `order_status_history` | `id BIGINT` identity, `order_id`, `from_status`, `to_status`, `changed_by`, `changed_at` | `pk_order_history`, `fk_history_order`, `fk_history_user`; `ix_history_order` |
| `stock_movements` | `id BIGINT` identity, `product_id`, `delta INT`, `reason` (`IMPORT`, `SALE`, `RETURN`, `ADJUST`), `order_id`, `created_by`, `created_at` | `pk_stock_movements`, `fk_movements_product`, `fk_movements_order`, `fk_movements_user`; `ck_movements_reason`; `ck_movements_delta` (IMPORT/RETURN `> 0`, SALE `< 0`, ADJUST `<> 0`); `ck_movements_sale_order` (`reason <> 'SALE' OR order_id IS NOT NULL`); `ix_movements_product(product_id, created_at)`; `uq_movements_sale(order_id, product_id) WHERE reason = 'SALE'` (V5) |

`order_items.sku`, `product_name`, `unit_price` và `orders.shipping_address`, `recipient_name`, `recipient_phone`, `total` là **snapshot có chủ đích**: giá hoặc tên sản phẩm đổi sau này không làm đổi đơn cũ. Không dùng cascade delete vì đơn đã bán không được xoá. `orders.total` chưa gồm phí ship hay giảm giá.

## 2. Sơ đồ quan hệ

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
    users ||--o{ addresses : owns
    users ||--o{ cart_items : keeps
    products ||--o{ cart_items : in
    users ||--o{ orders : places
    users |o--o{ order_status_history : changes
    users |o--o{ stock_movements : creates
    users ||..o{ login_attempts : "theo login (không FK)"
    orders ||--|{ order_items : contains
    products ||--o{ order_items : sold_as
    orders ||--o{ payments : paid_by
    orders ||--o{ order_status_history : tracks
    orders |o--o{ stock_movements : moves
```

Hãng chip (`chip_vendors`: NVIDIA, AMD) khác hãng làm card (`brands`: ASUS, MSI, Gigabyte). `login_attempts` không có khóa ngoại tới `users` vì lần đăng nhập sai có thể dùng tên không tồn tại.

## 3. Tài khoản database và phân quyền

Bốn role, mật khẩu lấy từ `.env` (không commit):

| Role | Quyền | Dùng cho |
| --- | --- | --- |
| `gpushop` | superuser | chỉ khởi tạo cluster và quản trị (`shared_buffers`, `pg_dump`, tạo role) |
| `gpushop_migrator` | `LOGIN`, `CREATE` trên schema `public`, sở hữu mọi object do Flyway tạo | chạy Flyway (`migrate` service) |
| `gpushop_app` | `USAGE` trên `public`; SELECT/INSERT/UPDATE/DELETE theo bảng (xem dưới); không `CREATE` trên schema | ứng dụng Tomcat |
| `gpushop_reader` | `USAGE` trên `public` (cấp bởi `01-roles.sh` hoặc psql superuser, không ở migration); chỉ `SELECT` bảng và sequence | DBeaver/psql kiểm tra, tuỳ chọn |

Chi tiết `gpushop_app`:

- `DELETE` chỉ trên `cart_items`, `addresses`; không `DELETE` trên `users`, `products`, `orders`… (xoá mềm bằng cột `active`).
- Append-only: không `UPDATE`, không `DELETE` trên `stock_movements`, `order_status_history`, `login_attempts` (chỉ `INSERT`/`SELECT`). Job dọn `login_attempts` quá 30 ngày chạy phía ứng dụng/DB admin.
- `payments`: `SELECT`/`INSERT` giữ nguyên; `UPDATE` chỉ được cột `status`, `provider_txn_id` (`REVOKE UPDATE ON payments` rồi `GRANT UPDATE (status, provider_txn_id)` ở V6); `amount`, `method`, `order_id`, `created_at` bất biến; không `DELETE` (V5).

Role, mật khẩu và quyền `USAGE` trên schema `public` của `gpushop_reader` được tạo ở `db/init/01-roles.sh` (chỉ chạy khi volume Postgres còn trống) hoặc bằng lệnh `psql` superuser trong `README.md` (volume cũ). `PUBLIC` mặc định đã có `USAGE` trên schema `public`, nên việc không cấp lại quyền này trong migration không ảnh hưởng quyền thực tế. `gpushop_migrator` không sở hữu schema `public` và không có grant option, nên migration không `GRANT USAGE` schema cho reader (câu đó chỉ là no-op kèm `WARNING 01007`). Migration chỉ `GRANT`/`REVOKE` quyền object và luôn bọc guard `IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = ...)` vì `TestDatabase` chạy migration bằng superuser `postgres` không có `01-roles.sh` — thiếu guard sẽ làm `mvn verify` đỏ.

## 4. Nguyên tắc tiền, trạng thái đơn và kho

### 4.1. Tiền

- `payments` là sổ ghi nhận tiền. Partial unique `uq_payments_success` bảo đảm mỗi đơn tối đa một dòng `SUCCESS`.
- `orders.status = 'PAID'` chỉ khi có dòng `payments` `SUCCESS`. Với COD, ghi `payments` `SUCCESS` đúng lúc đơn chuyển `COMPLETED`.
- Callback thanh toán (VNPay sau này): kiểm chữ ký và số tiền trước khi ghi; dùng `uq_payments_txn` và `uq_payments_success` chặn ghi trùng.

### 4.2. Máy trạng thái đơn COD

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED
    CONFIRMED --> PACKING
    PACKING --> SHIPPED
    SHIPPED --> COMPLETED
    SHIPPED --> RETURNED
    CONFIRMED --> CANCELLED
    PACKING --> CANCELLED
```

`PENDING_PAYMENT` và `PAID` có trong `CHECK` và `OrderStatus` nhưng dành cho thanh toán online sau này. `CANCELLED` chỉ trước `SHIPPED`; `RETURNED` chỉ sau `SHIPPED`; `COMPLETED`, `CANCELLED`, `RETURNED` là trạng thái kết thúc. Các chuyển do service kiểm soát (`OrderStatus.canTransitionTo`) và luôn dùng `UPDATE orders SET status = ?, updated_at = now(), version = version + 1 WHERE id = ? AND status = ?` trong cùng transaction để không chuyển hai lần.

### 4.3. Luật kho

| Chuyển | `inventory` | `stock_movements` |
| --- | --- | --- |
| Đặt đơn (reserve) | `reserved + q` nếu `on_hand - reserved >= q` | — |
| Hủy trước `SHIPPED` | `reserved - q` | — |
| Giao hàng (`SHIPPED`) | `on_hand - q`, `reserved - q` | `SALE`, `delta = -q`, `order_id` |
| Khách trả hàng (`RETURNED`) | `on_hand + q` | `RETURN`, `delta = +q`, `order_id` |
| Nhập kho / điều chỉnh | `on_hand + q` (tương ứng) | `IMPORT` / `ADJUST` |

- `inventory` chỉ theo dõi tồn **vật lý** (`on_hand`) và hàng đang giữ chỗ (`reserved`); sổ kho không ghi `reserved`.
- Bất biến: `inventory.on_hand = SUM(stock_movements.delta)` theo `product_id`.
- Lạc quan: service tự set `updated_at = now(), version = version + 1` trong cùng câu `UPDATE ... WHERE id = ? AND version = ?` (bảng `products`, `orders`), **không dùng trigger**. Xung đột (0 dòng cập nhật) báo `ConflictException` để người dùng tải lại.

## 5. Ghi chú migration

- `V1__baseline` → `V4__order_inventory`: nền, danh mục, người dùng/giỏ, đơn/kho/tiền.
- `V5__serial_expiry_integrity` (PR #16): thêm `orders.expires_at` + index, `uq_movements_sale`, `ck_movements_sale_order`, đồng bộ `BIGINT` cho danh mục chip/hãng, `cart_items.added_at/updated_at`, siết quyền app/reader — **và** tạo `serial_units` do bản nháp v1.
- `V6__align_v5_with_design` (PR này): xoá `serial_units` vì thiết kế chốt hoãn serial/bảo hành sang giai đoạn 3; thêm `ix_products_active_price`, `ix_users_role_active`; siết `UPDATE` cột `payments` còn `status`, `provider_txn_id`. V1–V5 giữ nguyên từng byte.

## 6. Collation

Database được tạo bằng `initdb` với ICU tiếng Việt qua `POSTGRES_INITDB_ARGS` trong `compose.yaml` (`--locale-provider=icu --icu-locale=vi-VN-x-icu --locale=C --encoding=UTF8`) — ngoài Flyway, nên DB test tạo bằng Testcontainers dùng collation mặc định của image. Kiểm tra trên DB dev:

```sql
SELECT datlocprovider, datcollate, datlocale FROM pg_database WHERE datname = 'gpushop';
-- PostgreSQL 17: i | C | vi-VN-x-icu  (ICU locale nằm ở datlocale, datcollate vẫn là C)
```

Volume cũ tạo bằng libc không nhận collation mới cho tới khi `docker compose down -v` (xoá dữ liệu dev).

## 7. Kiểm tra sau khi áp dụng

Chạy Flyway trên database trống (hoặc nâng cấp từ V5), nạp seed dev, rồi hai câu đối soát sau phải trả về **0 dòng**:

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

`InventoryReconciliationIT` chạy một chu trình thật (IMPORT → reserve → SHIPPED `SALE` → RETURNED `RETURN` → hủy trả `reserved`) rồi khẳng định hai câu đối soát trên trả 0 dòng cho dữ liệu của bài test. Bài test lọc theo `orders.id`/`product_id` của mình vì các IT khác (ví dụ `CheckoutSafetyIT`) cố tình để fixture không cân sổ.

## 8. Hoãn giai đoạn 3 (chưa làm bản này)

- `serial_units` + phiếu bảo hành/claim theo từng card (V6 đã xoá bảng nháp; migration giai đoạn 3 tạo lại cùng bảng bảo hành).
- `password_reset_tokens` và `email_verifications` (lưu hash token, `expires_at`, `used_at`).
- Hoàn tiền VNPay: cách ghi dòng payment refund (hiện `payments.status` đã có `REFUNDED`, chưa có luồng).
- Đa kho, phí ship, mã giảm giá.
- `order_code` riêng cho khách nhìn; hiện mã đơn chính là `orders.id`.

## 9. Cần quyết định sau

1. Có bán thêm sản phẩm ngoài GPU không? Nếu có, cần thêm `categories`.
2. Một kho hay nhiều kho? Thiết kế hiện tại giả định một kho.
