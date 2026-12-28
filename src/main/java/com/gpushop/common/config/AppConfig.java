package com.gpushop.common.config;

import java.util.function.Function;

/** Cấu hình đọc từ biến môi trường. Không đặt mặc định cho mật khẩu. */
public record AppConfig(String dbUrl, String dbUser, String dbPassword, int dbPoolSize, boolean cookieSecure) {

    public static AppConfig from(Function<String, String> env) {
        return new AppConfig(
                required(env, "DB_URL"),
                required(env, "DB_USER"),
                required(env, "DB_PASSWORD"),
                Integer.parseInt(optional(env, "DB_POOL_SIZE", "10")),
                Boolean.parseBoolean(optional(env, "COOKIE_SECURE", "false")));
    }

    private static String required(Function<String, String> env, String name) {
        String value = env.apply(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment variable " + name);
        }
        return value;
    }

    private static String optional(Function<String, String> env, String name, String fallback) {
        String value = env.apply(name);
        return value == null || value.isBlank() ? fallback : value;
    }

    @Override
    public String toString() {
        return "AppConfig[dbUrl=" + dbUrl + ", dbUser=" + dbUser + "]";
    }
}
