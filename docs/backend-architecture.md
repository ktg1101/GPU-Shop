# GPU-Shop: kiến trúc back-end

Ngày 28/12/2026 · PostgreSQL 17 · Java 21 · Tomcat 11

## Bối cảnh

Trang chủ JSP đã xong, database đã chuyển sang PostgreSQL, nhưng back-end mới là khung: `CatalogService` trả dữ liệu mẫu, chưa có DataSource, driver, đăng nhập, giỏ, đặt đơn hay test. Mục tiêu: dự án cá nhân nhưng **chạy được như bán thật** và xử lý được các sự cố thực tế.

Đã chốt: COD trước (VNPay sau), có trang quản trị, một người làm, chia được 4 luồng song song. Chưa có thời hạn.

Chưa làm ở bản này: VNPay, serial/bảo hành, email và quên mật khẩu, thống kê doanh thu.

## 1. Kiến trúc

Modular monolith, giữ đúng mã hiện có. Không Spring, không microservices.

```
Trình duyệt ─HTTPS─> Caddy ─> Tomcat 11 (gpushop.war)
                                Filter   : mã yêu cầu, header, CSRF, phân quyền
                                Servlet  : đọc và kiểm tra tham số, forward / redirect (PRG)
                                Service  : nghiệp vụ, mở transaction (duy nhất ở đây)
                                Repository: SQL qua JDBC, nhận Connection
                              HikariCP ─> PostgreSQL 17 <─ Flyway (bước riêng)
```

| Module (`com.gpushop.*`) | Trách nhiệm | URL chính |
| --- | --- | --- |
| identity | đăng ký, đăng nhập, đăng xuất, địa chỉ | `/register` `/login` `/logout` `/account/*` |
| catalog | danh sách, lọc, phân trang, chi tiết | `/` `/products` `/products/{sku}` |
| cart | giỏ (khách dùng session, gộp vào DB khi đăng nhập) | `/cart` |
| order | checkout, lịch sử, máy trạng thái | `/account/checkout` `/account/orders` |
| inventory | giữ chỗ, nhập, xuất, sổ kho | gọi qua Service |
| payment | ghi nhận thu COD; chỗ cắm VNPay | gọi qua Service |
| admin | sản phẩm, kho, đơn, khóa tài khoản | `/admin/*` |

Quy tắc: module chỉ gọi module khác qua Service; thao tác nhiều module dùng chung một `Connection`; lắp đối tượng một lần trong `common/AppContextListener` (mới).

Thêm thư viện: `postgresql`, HikariCP, BCrypt, SLF4J + Logback, JUnit 5, Testcontainers (ghim bản ổn định mới nhất khi làm).

## 2. Dữ liệu

`V1` giữ nguyên. Viết hết migration ngay giai đoạn 0 để 4 luồng không đụng số phiên bản. Bản đề xuất trong `docs/database-analysis-design.md` viết cho **SQL Server**, đã chuyển sang PostgreSQL (`TIMESTAMPTZ`, cột `version INT` thay `ROWVERSION`); tài liệu hiện mô tả đúng schema V1–V6.

- `V2__catalog`: `chip_vendors`, `gpu_chips`, `brands`, `gpu_specs`, cổng, đầu nguồn, ảnh; cột mới cho `products` (`version`, `price > 0`).
- `V3__identity_cart`: `addresses`, `cart_items`, `login_attempts`; `users.created_at`.
- `V4__order_inventory`: `payments`, `order_status_history`, `stock_movements`; thông tin người nhận, `payment_method`, `version`; thêm trạng thái `RETURNED`; đổi khóa chống trùng thành `UNIQUE (user_id, idempotency_key)`.
- `V5__serial_expiry_integrity`: `orders.expires_at` + index chờ thanh toán, `uq_movements_sale` (mỗi đơn một dòng `SALE`/sản phẩm), đồng bộ `BIGINT` cho danh mục chip/hãng, `cart_items.added_at/updated_at`, siết quyền app/reader — bản nháp v1 có tạo `serial_units`.
- `V6__align_v5_with_design`: xoá `serial_units` (thiết kế chốt hoãn serial/bảo hành sang giai đoạn 3), thêm `ix_products_active_price`, `ix_users_role_active`, siết `UPDATE` trên `payments` còn cột `status`, `provider_txn_id`, cấp `USAGE` schema cho `gpushop_reader`. V1–V5 không đổi.
- Dữ liệu mẫu để thư mục riêng, chỉ nạp ở dev.
- Bốn tài khoản DB: `gpushop` (superuser, chỉ khởi tạo/quản trị), `gpushop_migrator` (DDL, sở hữu object), `gpushop_app` (DML; DELETE chỉ trên `cart_items`, `addresses`; `stock_movements`/`order_status_history`/`login_attempts` append-only; `payments` chỉ UPDATE cột `status`, `provider_txn_id`), `gpushop_reader` (chỉ SELECT). Tạo role ở `db/init/01-roles.sh` (volume mới) hoặc lệnh `psql` trong README (volume cũ); migration chỉ GRANT/REVOKE có guard `pg_roles`.
- Collation: DB được `initdb` với ICU `vi-VN-x-icu` qua `POSTGRES_INITDB_ARGS` (ngoài Flyway), kiểm `datlocprovider, datcollate, datlocale` → `i | C | vi-VN-x-icu`; volume cũ phải `docker compose down -v` mới nhận.

## 3. Luồng lõi

**Checkout (một transaction, READ COMMITTED):**
1. Nhận CSRF token, `idempotency_key` (sinh khi mở trang checkout), địa chỉ, tổng tiền khách đã thấy.
2. Khóa đã có đơn của user này thì trả lại đơn đó.
3. Đọc và khóa giỏ (`FOR UPDATE`), lấy giá từ DB. Tổng khác số khách đã thấy thì dừng, hiện giá mới.
4. `INSERT orders` **trước** khi giữ hàng, để yêu cầu bấm đúp dừng ở khóa duy nhất thay vì báo nhầm "hết hàng".
5. Giữ chỗ từng món theo thứ tự `product_id` bằng `InventoryRepository.reserve()`; một món thiếu thì rollback cả đơn.
6. Ghi `order_items`, `payments` (PENDING), lịch sử; xóa giỏ; commit.

**Trạng thái đơn COD:**
```
CONFIRMED ─> PACKING ─> SHIPPED ─> COMPLETED (ghi đã thu tiền)
    └───────────┴─> CANCELLED      └─> RETURNED (khách không nhận hàng)
```

| Chuyển | Kho |
| --- | --- |
| Đặt đơn | `reserved + q` |
| Hủy | `reserved - q` |
| SHIPPED | `on_hand - q`, `reserved - q`, sổ kho `SALE` |
| RETURNED | `on_hand + q`, sổ kho `RETURN` |

Đổi trạng thái luôn bằng `UPDATE ... WHERE id = ? AND status = ?`, nên không trả kho hai lần.

## 4. Sự cố thực tế và cách xử lý

| Sự cố | Xử lý | Test |
| --- | --- | --- |
| Hai người mua chiếc cuối | UPDATE có điều kiện | 2 luồng, đúng 1 đơn |
| Bấm đúp, tải lại, mất mạng lúc commit | Khóa chống trùng | gửi lại, không tạo đơn mới |
| Giá đổi khi đang thanh toán | So tổng tiền, yêu cầu xác nhận lại | sửa giá giữa chừng |
| Deadlock | Khóa theo thứ tự; `TransactionManager` thử lại tối đa 3 lần với `40P01`, `40001` | đơn chéo sản phẩm |
| Lỗi giữa checkout, app chết | Rollback | chèn lỗi giả |
| DB sập, pool cạn | Timeout kết nối và truy vấn, trang 503, `/ready` báo lỗi | dừng container postgres |
| Hai admin sửa cùng lúc | Cột `version`, báo xung đột | 2 form cũ |
| Admin hủy trong khi người khác giao | Điều kiện theo trạng thái | 2 luồng |
| Khách bom hàng COD | `RETURNED`, nhập lại kho | kiểm sổ kho |
| Dò mật khẩu | Giới hạn theo tài khoản và IP | nhiều lần sai |
| Xem đơn người khác (IDOR) | Truy vấn luôn kèm `user_id` | đổi id trên URL |
| Admin bị thu quyền, phiên còn sống | `/admin/*` kiểm lại quyền từ DB | khóa rồi gọi lại |
| Tồn kho lệch | Câu đối soát định kỳ, ghi cảnh báo | phải trả 0 dòng |
| Migration hỏng, mất dữ liệu | Backup hằng ngày + WAL, sửa tiến bằng migration mới | khôi phục thử |

Khi thêm VNPay: callback lặp, sai số tiền, chữ ký giả, callback đến sau khi đơn hết hạn; cần `expires_at` và job hủy đơn.

## 5. Sửa trong mã hiện có

- `common/web/SecurityFilter.java`: đang tạo session cho cả file tĩnh; bỏ qua `/assets/*`; thêm CSP.
- `common/db/TransactionManager.java`: thêm thử lại cho lỗi tạm thời (chỉ cho công việc không gọi dịch vụ ngoài).
- `WEB-INF/web.xml`: trang lỗi 403/404/500/503, cookie `secure` ở production; SameSite=Lax trong `context.xml`.
- `catalog/CatalogService.java`, `HomeServlet.java`: thay dữ liệu mẫu bằng `ProductRepository`, lọc và phân trang trong SQL.
- `common/web/HealthServlet.java`: giữ `/health`, thêm `/ready` kiểm tra DB.
- `compose.yaml`, `.env.example`: truyền biến DB cho `app`, tạo bốn tài khoản DB, thêm Caddy.
- `README.md` và hai tài liệu trong `docs/`: cập nhật phần còn ghi SQL Server.

## 6. Thứ tự làm

**Giai đoạn 0, làm tuần tự:** ghi thiết kế này vào `docs/backend-architecture.md` (nhánh riêng); thư viện, DataSource, `AppContextListener`, xử lý lỗi, log; migration V2–V4; chữ ký các Service; khung Testcontainers, CI. Xong khi build và migration xanh.

**Giai đoạn 1, bốn luồng song song:**

| Luồng | Việc | Phụ thuộc |
| --- | --- | --- |
| A | identity, filter phân quyền, JSP đăng nhập và tài khoản | GĐ 0 |
| B | catalog, chi tiết sản phẩm, admin sản phẩm | GĐ 0 |
| C | giỏ, checkout, tồn kho | chữ ký Service của A, B |
| D | admin đơn và kho, máy trạng thái, payment COD | dữ liệu đơn từ C (test bằng fixture) |

Mỗi luồng một nhánh và PR, gộp nhỏ, thường xuyên. JSP mới dùng lại giao diện của `home.jsp` và `home.css`.

**Giai đoạn 2:** test sự cố ở mục 4, HTTPS, backup và diễn tập khôi phục, giám sát, smoke test.

**Giai đoạn 3 (sau):** VNPay sandbox, serial/bảo hành, email.

## 7. Kiểm chứng

1. `mvn -B verify`: unit test và integration test trên PostgreSQL thật (Testcontainers).
2. `docker compose up --build` trên database trống; `/ready` trả OK.
3. Luồng tay: đăng ký → lọc GPU → thêm giỏ → đặt đơn → admin đóng gói, giao, hoàn tất; thử hủy và trả hàng.
4. Chạy đủ cột "Test" ở mục 4.
5. Hai câu đối soát (tổng đơn, tồn kho so với sổ kho) trả 0 dòng.
6. Khôi phục backup sang database trống và kiểm số dòng.
