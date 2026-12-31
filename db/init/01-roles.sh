#!/bin/sh
# Chạy một lần khi volume Postgres còn trống: tạo tài khoản migration, ứng dụng và chỉ đọc.
set -eu
psql -v ON_ERROR_STOP=1 -v migrator_pw="$DB_MIGRATOR_PASSWORD" -v app_pw="$DB_APP_PASSWORD" \
     -v reader_pw="$DB_READER_PASSWORD" \
     --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<'SQL'
CREATE ROLE gpushop_migrator LOGIN PASSWORD :'migrator_pw';
CREATE ROLE gpushop_app LOGIN PASSWORD :'app_pw';
CREATE ROLE gpushop_reader LOGIN PASSWORD :'reader_pw';
GRANT CREATE, USAGE ON SCHEMA public TO gpushop_migrator;
GRANT USAGE ON SCHEMA public TO gpushop_app;
GRANT USAGE ON SCHEMA public TO gpushop_reader;
ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public
  GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO gpushop_app;
ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public
  GRANT USAGE, SELECT ON SEQUENCES TO gpushop_app;
ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public
  GRANT SELECT ON TABLES TO gpushop_reader;
ALTER DEFAULT PRIVILEGES FOR ROLE gpushop_migrator IN SCHEMA public
  GRANT USAGE, SELECT ON SEQUENCES TO gpushop_reader;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO gpushop_reader;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO gpushop_reader;
SQL
