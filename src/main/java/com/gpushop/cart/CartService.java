package com.gpushop.cart;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Luồng C. */
public interface CartService {
    record CartLine(long productId, int quantity) {
    }

    record CartViewLine(long productId, String sku, String name, BigDecimal unitPrice, int quantity) {
    }

    record CartView(List<CartViewLine> lines, BigDecimal total) {
    }

    CartView view(long userId) throws SQLException;

    /** quantity = 0 nghĩa là xoá món. */
    void setQuantity(long userId, long productId, int quantity) throws SQLException;

    /** Gộp giỏ trong session của khách vào giỏ đã lưu khi đăng nhập. */
    void merge(long userId, Map<Long, Integer> sessionCart) throws SQLException;

    /** Đọc và khoá giỏ (FOR UPDATE), sắp theo productId. */
    List<CartLine> lockLines(Connection connection, long userId) throws SQLException;

    void remove(Connection connection, long userId, List<CartLine> lines) throws SQLException;
}
