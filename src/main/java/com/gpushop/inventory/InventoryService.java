package com.gpushop.inventory;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Luồng C. Phương thức nhận Connection chạy trong transaction của bên gọi. */
public interface InventoryService {
    record Line(long productId, int quantity) {
    }

    void createStock(Connection connection, long productId) throws SQLException;

    /** false khi không đủ hàng. Gọi theo thứ tự productId tăng dần. */
    boolean reserve(Connection connection, long productId, int quantity) throws SQLException;

    void release(Connection connection, List<Line> lines) throws SQLException;

    /** Xuất kho: giảm on_hand và reserved, ghi sổ SALE. */
    void ship(Connection connection, long orderId, long adminId, List<Line> lines) throws SQLException;

    /** Hàng hoàn: tăng on_hand, ghi sổ RETURN. */
    void restock(Connection connection, long orderId, long adminId, List<Line> lines) throws SQLException;

    void receive(long productId, int quantity, long adminId) throws SQLException;
}
