-- V5 (PR #16) là bản nháp v1, lệch thiết kế đã chốt. V5 đã nằm trên main nên
-- không sửa được (Flyway kiểm checksum); mọi chỉnh sửa nằm ở migration này.

-- Thiết kế chốt hoãn serial và bảo hành sang giai đoạn 3 (xem docs/backend-architecture.md),
-- nên bỏ bảng serial_units do V5 tạo (chưa ứng dụng nào dùng). Migration giai đoạn 3
-- sẽ tạo lại bảng này cùng phiếu bảo hành.
DROP TABLE serial_units;

-- Hai chỉ mục còn thiếu theo thiết kế
-- Danh mục đang bán: lọc và sắp xếp theo giá
CREATE INDEX ix_products_active_price ON products(price) WHERE active;
-- Danh sách tài khoản đang hoạt động theo vai trò
CREATE INDEX ix_users_role_active ON users(role, created_at) WHERE active;

DO $$
BEGIN
  -- Siết quyền cột của sổ tiền: amount, method, order_id, created_at bất biến.
  -- DELETE đã bị thu hồi ở V5; SELECT/INSERT giữ nguyên.
  IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'gpushop_app') THEN
    REVOKE UPDATE ON payments FROM gpushop_app;
    GRANT UPDATE (status, provider_txn_id) ON payments TO gpushop_app;
  END IF;

  -- Không GRANT USAGE schema public cho gpushop_reader ở đây: migrator không sở hữu
  -- schema public nên câu lệnh chỉ là no-op kèm WARNING 01007. Quyền USAGE của reader
  -- do db/init/01-roles.sh (volume mới) hoặc lệnh psql superuser trong README (volume cũ) cấp.
END $$;
