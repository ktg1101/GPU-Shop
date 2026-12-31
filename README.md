# GPUShop



## Cấu trúc

```
src/main/java/com/gpushop/
  common/config  cấu hình từ biến môi trường
  common/db      connection pool, transaction
  common/web     filter, health, ready, trang lỗi
  catalog identity cart order inventory payment warranty admin
src/main/resources/db/migration   migration Flyway
src/main/webapp/WEB-INF           web.xml, views/ (JSP)
db/init, db/seed                  tài khoản database, dữ liệu mẫu dev
docs/                             đánh giá và thiết kế
```

## Chạy trên máy

1. `cp .env.example .env`, đặt `POSTGRES_PASSWORD`, `DB_MIGRATOR_PASSWORD`, `DB_APP_PASSWORD`, `DB_READER_PASSWORD`.
2. `docker compose up --build`
3. Mở http://localhost:8080/ (trang chủ); `/health` kiểm tra ứng dụng, `/ready` kiểm tra cả database.
4. Kết nối database từ máy (DBeaver/psql): `localhost:5555`, database `gpushop`, user `gpushop` (quản trị), `gpushop_migrator` (migration), `gpushop_app` (ứng dụng) hoặc `gpushop_reader` (chỉ đọc, tuỳ chọn). Cổng chỉ bind `127.0.0.1`, không mở ra LAN.

Nếu đã có volume database từ trước, chạy `docker compose down -v && docker compose up -d` (xoá dữ liệu dev) để tạo lại tài khoản và nhận collation ICU mới (`vi-VN-x-icu`).

Reset/reseed nhanh: `docker compose down -v && docker compose up -d`.

Sao lưu: `docker compose exec postgres pg_dump -U gpushop -d gpushop -Fc > gpushop-$(date +%F).dump`.

Test: `mvn verify` (cần Docker cho integration test, hoặc đặt `TEST_DB_URL`).

## Database

- Chỉ MỘT stack được chạy `migrate` vào database `gpushop` dùng chung. Migration chạy bằng `gpushop_migrator`, ứng dụng kết nối bằng `gpushop_app`; `gpushop_reader` là tài khoản chỉ đọc tuỳ chọn.
- `payments` là sổ ghi nhận tiền: `orders.status = 'PAID'` chỉ khi có bản ghi `payments` trạng thái `SUCCESS`; với COD, ghi `payments.status = 'SUCCESS'` khi đơn `COMPLETED`. Ứng dụng không xoá cứng — xoá mềm bằng cột `active`; chỉ được cập nhật `payments.status` và `provider_txn_id`.
- `V6__align_v5_with_design` bỏ `serial_units` do bản nháp V5 tạo: thiết kế chốt hoãn serial/bảo hành sang giai đoạn 3 nên bảng chưa dùng được xoá; migration giai đoạn 3 sẽ tạo lại.
- `login_attempts`: database chỉ cho ứng dụng `INSERT`; job phía ứng dụng dọn các bản ghi quá 30 ngày.
- `db/init/01-roles.sh` chỉ chạy trên volume trống. Với volume đã có, tạo tài khoản đọc bằng một lệnh (thay mật khẩu trước khi chạy):

```sh
docker compose exec postgres psql -U gpushop -d gpushop -c "CREATE ROLE gpushop_reader LOGIN PASSWORD 'doi-mat-khau-nay'; GRANT USAGE ON SCHEMA public TO gpushop_reader; GRANT SELECT ON ALL TABLES IN SCHEMA public TO gpushop_reader; GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO gpushop_reader; ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public GRANT SELECT ON TABLES TO gpushop_reader; ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO gpushop_reader;"
```

Đối soát dữ liệu (hai câu dưới phải trả về 0 dòng):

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

## Quy tắc

- Luồng gọi: Filter → Servlet → Service → Repository. Chỉ Service mở transaction.
- Trang quản trị nằm dưới `/admin/*`, trang cá nhân dưới `/account/*`.
- Mọi POST gửi kèm `csrfToken`. JSP in dữ liệu bằng `c:out`.
- Không sửa migration đã áp dụng ở môi trường chung; thêm file `V2__...`.
- Không commit `.env` hay bí mật.

## Chưa có


