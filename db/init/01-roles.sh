#!/bin/sh
# Chạy một lần khi volume Postgres còn trống: tạo tài khoản migration và tài khoản ứng dụng.
set -eu
psql -v ON_ERROR_STOP=1 -v migrator_pw="$DB_MIGRATOR_PASSWORD" -v app_pw="$DB_APP_PASSWORD" \
     --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<'SQL'
CREATE ROLE gpushop_migrator LOGIN PASSWORD :'migrator_pw';
CREATE ROLE gpushop_app LOGIN PASSWORD :'app_pw';
GRANT CREATE, USAGE ON SCHEMA public TO gpushop_migrator;
GRANT USAGE ON SCHEMA public TO gpushop_app;
ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public
  GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO gpushop_app;
ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public
  GRANT USAGE, SELECT ON SEQUENCES TO gpushop_app;
SQL
