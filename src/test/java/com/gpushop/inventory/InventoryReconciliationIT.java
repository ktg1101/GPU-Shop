package com.gpushop.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.gpushop.common.db.TransactionManager;
import com.gpushop.support.TestDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Chạy một chu trình kho thật rồi kiểm hai câu đối soát ở docs/database-analysis-design.md mục 7:
 * tổng đơn so với chi tiết, tồn kho so với sổ kho. Chạy trên PostgreSQL thật.
 */
class InventoryReconciliationIT {
    private static TransactionManager transactions;

    @BeforeAll
    static void setUp() throws Exception {
        transactions = new TransactionManager(TestDatabase.dataSource());
    }

    @Test
    void reconciliationQueriesReturnNoRowsAfterFullStockCycle() throws Exception {
        String id = UUID.randomUUID().toString().substring(0, 8);
        InventoryRepository inventory = new InventoryRepository();

        long product = transactions.inTransaction(c -> {
            long chip = insert(c, "INSERT INTO gpu_chips (vendor_id, model, architecture) "
                    + "VALUES (1, '" + id + "', 'test') RETURNING id");
            long brand = insert(c, "INSERT INTO brands (name) VALUES ('" + id + "') RETURNING id");
            long created = insert(c, "INSERT INTO products (sku, name, price, chip_id, brand_id, warranty_months) "
                    + "VALUES ('" + id + "', 'card', 1000, " + chip + ", " + brand + ", 36) RETURNING id");
            // Nhập kho 5 card, ghi kèm sổ kho IMPORT
            execute(c, "INSERT INTO inventory (product_id, on_hand) VALUES (" + created + ", 5)");
            execute(c, "INSERT INTO stock_movements (product_id, delta, reason) "
                    + "VALUES (" + created + ", 5, 'IMPORT')");
            return created;
        });

        long buyer = transactions.inTransaction(c -> insert(c,
                "INSERT INTO users (username, email, password_hash) VALUES ('" + id + "', '" + id
                        + "@example.test', 'x') RETURNING id"));

        // Đơn 2 card: giữ chỗ, giao hàng (SALE), rồi khách trả hàng (RETURN)
        long shippedOrder = transactions.inTransaction(c -> {
            long order = order(c, buyer, 2000);
            execute(c, "INSERT INTO order_items (order_id, product_id, sku, product_name, unit_price, quantity) "
                    + "VALUES (" + order + ", " + product + ", '" + id + "', 'card', 1000, 2)");
            assertTrue(inventory.reserve(c, product, 2));
            execute(c, "UPDATE orders SET status = 'PACKING' WHERE id = " + order);
            execute(c, "UPDATE orders SET status = 'SHIPPED' WHERE id = " + order + " AND status = 'PACKING'");
            execute(c, "UPDATE inventory SET on_hand = on_hand - 2, reserved = reserved - 2 "
                    + "WHERE product_id = " + product);
            execute(c, "INSERT INTO stock_movements (product_id, delta, reason, order_id) "
                    + "VALUES (" + product + ", -2, 'SALE', " + order + ")");
            return order;
        });
        assertEquals(0, inventoryState(product, "reserved"));
        assertEquals(3, inventoryState(product, "on_hand"));
        assertOrderReconciles(shippedOrder);
        assertInventoryReconciles(product);

        transactions.inTransaction(c -> {
            execute(c, "UPDATE orders SET status = 'RETURNED' WHERE id = " + shippedOrder
                    + " AND status = 'SHIPPED'");
            execute(c, "UPDATE inventory SET on_hand = on_hand + 2 WHERE product_id = " + product);
            execute(c, "INSERT INTO stock_movements (product_id, delta, reason, order_id) "
                    + "VALUES (" + product + ", 2, 'RETURN', " + shippedOrder + ")");
            return null;
        });
        assertEquals(5, inventoryState(product, "on_hand"));

        // Đơn 1 card: giữ chỗ rồi hủy, chỉ trả reserved, tồn vật lý không đổi
        transactions.inTransaction(c -> {
            long order = order(c, buyer, 1000);
            execute(c, "INSERT INTO order_items (order_id, product_id, sku, product_name, unit_price, quantity) "
                    + "VALUES (" + order + ", " + product + ", '" + id + "', 'card', 1000, 1)");
            assertTrue(inventory.reserve(c, product, 1));
            assertEquals(1, queryInt(c, "SELECT reserved FROM inventory WHERE product_id = " + product));
            execute(c, "UPDATE orders SET status = 'CANCELLED' WHERE id = " + order
                    + " AND status = 'CONFIRMED'");
            execute(c, "UPDATE inventory SET reserved = reserved - 1 WHERE product_id = " + product);
            assertOrderReconciles(order);
            return null;
        });

        assertEquals(5, inventoryState(product, "on_hand"));
        assertEquals(0, inventoryState(product, "reserved"));
        assertOrderReconciles(shippedOrder);
        assertInventoryReconciles(product);
    }

    private static long order(Connection connection, long userId, long total) throws SQLException {
        return insert(connection, "INSERT INTO orders (user_id, status, total, shipping_address, "
                + "idempotency_key, recipient_name, recipient_phone, payment_method) VALUES (" + userId
                + ", 'CONFIRMED', " + total + ", 'addr', '" + UUID.randomUUID()
                + "', 'n', '0900000000', 'COD') RETURNING id");
    }

    // Lọc theo đơn của bài test vì các IT khác cố tình để dữ liệu fixture không đối soát được
    private static void assertOrderReconciles(long orderId) throws SQLException {
        String sql = "SELECT o.id FROM orders o LEFT JOIN order_items i ON i.order_id = o.id "
                + "WHERE o.id = " + orderId + " "
                + "GROUP BY o.id, o.total HAVING o.total <> COALESCE(SUM(i.unit_price * i.quantity), 0)";
        assertEquals(0, countRows(sql));
    }

    // Lọc theo sản phẩm của bài test, xem ghi chú ở assertOrderReconciles
    private static void assertInventoryReconciles(long productId) throws SQLException {
        String sql = "SELECT v.product_id FROM inventory v LEFT JOIN stock_movements m "
                + "ON m.product_id = v.product_id WHERE v.product_id = " + productId + " "
                + "GROUP BY v.product_id, v.on_hand HAVING v.on_hand <> COALESCE(SUM(m.delta), 0)";
        assertEquals(0, countRows(sql));
    }

    private static int countRows(String sql) throws SQLException {
        return transactions.inTransaction(c -> {
            try (PreparedStatement statement = c.prepareStatement(sql);
                 ResultSet result = statement.executeQuery()) {
                int rows = 0;
                while (result.next()) {
                    rows++;
                }
                return rows;
            }
        });
    }

    private static int inventoryState(long productId, String column) throws SQLException {
        return transactions.inTransaction(c -> queryInt(c,
                "SELECT " + column + " FROM inventory WHERE product_id = " + productId));
    }

    private static int queryInt(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getInt(1);
        }
    }

    private static void execute(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        }
    }

    private static long insert(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getLong(1);
        }
    }
}
