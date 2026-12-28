package com.gpushop.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Comparator;
import java.util.List;
import org.postgresql.ds.PGSimpleDataSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * PostgreSQL thật đã chạy đủ migration, dùng chung cho một lần chạy test.
 * Đặt TEST_DB_URL (database trống, user postgres) để dùng server có sẵn thay cho Docker.
 */
public final class TestDatabase {
    private static PGSimpleDataSource dataSource;

    private TestDatabase() {
    }

    public static synchronized PGSimpleDataSource dataSource() throws SQLException, IOException {
        if (dataSource == null) {
            PGSimpleDataSource created = new PGSimpleDataSource();
            String external = System.getenv("TEST_DB_URL");
            if (external != null) {
                created.setUrl(external);
                created.setUser("postgres");
            } else {
                PostgreSQLContainer container = new PostgreSQLContainer("postgres:17-alpine");
                container.start(); // Testcontainers tự dọn khi JVM thoát
                created.setUrl(container.getJdbcUrl());
                created.setUser(container.getUsername());
                created.setPassword(container.getPassword());
            }
            migrate(created);
            dataSource = created;
        }
        return dataSource;
    }

    private static void migrate(PGSimpleDataSource target) throws SQLException, IOException {
        List<Path> scripts;
        try (var files = Files.list(Path.of("src/main/resources/db/migration"))) {
            scripts = files.filter(p -> p.getFileName().toString().matches("V\\d+__.*\\.sql"))
                    .sorted(Comparator.comparingInt((Path p) -> Integer.parseInt(
                            p.getFileName().toString().substring(1).split("__")[0])))
                    .toList();
        }
        try (Connection connection = target.getConnection(); Statement statement = connection.createStatement()) {
            for (Path script : scripts) {
                statement.execute(Files.readString(script));
            }
        }
    }
}
