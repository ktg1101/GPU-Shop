package com.gpushop.common.db;

import com.gpushop.common.config.AppConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class DataSources {
    private DataSources() {
    }

    /** Có timeout ở mọi bước để database chậm hoặc sập không treo toàn bộ luồng của Tomcat. */
    public static HikariDataSource create(AppConfig config) {
        HikariConfig hikari = new HikariConfig();
        hikari.setDriverClassName("org.postgresql.Driver");
        hikari.setJdbcUrl(config.dbUrl());
        hikari.setUsername(config.dbUser());
        hikari.setPassword(config.dbPassword());
        hikari.setMaximumPoolSize(config.dbPoolSize());
        hikari.setConnectionTimeout(3_000);
        hikari.setValidationTimeout(2_000);
        hikari.setConnectionInitSql("SET statement_timeout = 5000; SET lock_timeout = 3000");
        // Ứng dụng vẫn khởi động khi database chưa sẵn sàng; /ready sẽ báo 503
        hikari.setInitializationFailTimeout(-1);
        hikari.addDataSourceProperty("connectTimeout", "3");
        hikari.addDataSourceProperty("socketTimeout", "15");
        return new HikariDataSource(hikari);
    }
}
