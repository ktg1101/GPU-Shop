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

1. `cp .env.example .env`, đặt `POSTGRES_PASSWORD`, `DB_MIGRATOR_PASSWORD`, `DB_APP_PASSWORD`.
2. `docker compose up --build`
3. Mở http://localhost:8080/ (trang chủ); `/health` kiểm tra ứng dụng, `/ready` kiểm tra cả database.
4. Kết nối database từ máy (DBeaver/psql): `localhost:5555`, database `gpushop`, user `gpushop` (quản trị), `gpushop_migrator` (migration) hoặc `gpushop_app` (ứng dụng). Cổng chỉ bind `127.0.0.1`, không mở ra LAN.

Nếu đã có volume database từ trước, chạy `docker compose down -v` (xoá dữ liệu dev) để tạo lại hai tài khoản.

Test: `mvn verify` (cần Docker cho integration test, hoặc đặt `TEST_DB_URL`).

## Quy tắc

- Luồng gọi: Filter → Servlet → Service → Repository. Chỉ Service mở transaction.
- Trang quản trị nằm dưới `/admin/*`, trang cá nhân dưới `/account/*`.
- Mọi POST gửi kèm `csrfToken`. JSP in dữ liệu bằng `c:out`.
- Không sửa migration đã áp dụng ở môi trường chung; thêm file `V2__...`.
- Không commit `.env` hay bí mật.

## Chưa có


