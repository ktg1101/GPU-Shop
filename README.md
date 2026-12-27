# GPUShop

Website bán GPU: Java 21, Jakarta Servlet/JSP, JDBC, PostgreSQL 17, Tomcat 11.
Đây là **khung dự án**, chưa có chức năng mua hàng.

## Cấu trúc

```
src/main/java/com/gpushop/
  common/db      transaction
  common/web     filter bảo mật, health
  catalog identity cart order inventory payment warranty admin
src/main/resources/db/migration   migration Flyway
src/main/webapp/WEB-INF           web.xml, views/ (JSP)
docs/                             đánh giá và thiết kế
```

## Chạy trên máy

1. `cp .env.example .env`, đặt `POSTGRES_PASSWORD`.
2. `docker compose up --build`
3. Mở http://localhost:8080/health

## Quy tắc

- Luồng gọi: Filter → Servlet → Service → Repository. Chỉ Service mở transaction.
- Trang quản trị nằm dưới `/admin/*`, trang cá nhân dưới `/account/*`.
- Mọi POST gửi kèm `csrfToken`. JSP in dữ liệu bằng `c:out`.
- Không sửa migration đã áp dụng ở môi trường chung; thêm file `V2__...`.
- Không commit `.env` hay bí mật.

## Chưa có

DataSource/HikariCP, PostgreSQL JDBC driver, JSTL, test tự động, các bảng GPU còn lại trong thiết kế (V2 trở đi).
