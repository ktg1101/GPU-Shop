package com.gpushop.inventory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public final class InventoryRepository {
    /** Giữ chỗ bằng một câu UPDATE có điều kiện; false nghĩa là không đủ hàng. */
    public boolean reserve(Connection connection, long productId, int quantity) throws SQLException {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        String sql = "UPDATE inventory SET reserved = reserved + ? "
                + "WHERE product_id = ? AND on_hand - reserved >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, quantity);
            statement.setLong(2, productId);
            statement.setInt(3, quantity);
            return statement.executeUpdate() == 1;
        }
    }
}
