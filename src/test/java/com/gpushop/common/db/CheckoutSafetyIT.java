package com.gpushop.common.db;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.gpushop.inventory.InventoryRepository;
import com.gpushop.support.TestDatabase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Các bảo đảm mà checkout dựa vào, chạy trên PostgreSQL thật. */
class CheckoutSafetyIT {
    private static TransactionManager transactions;

    @BeforeAll
    static void setUp() throws Exception {
        transactions = new TransactionManager(TestDatabase.dataSource());
    }

    @Test
    void onlyOneBuyerGetsTheLastCard() throws Exception {
        long product = productWithStock(1);
        CyclicBarrier start = new CyclicBarrier(2);
        InventoryRepository inventory = new InventoryRepository();
        Callable<Boolean> buy = () -> {
            start.await(10, TimeUnit.SECONDS);
            return transactions.inTransaction(c -> inventory.reserve(c, product, 1));
        };
        try (var pool = Executors.newFixedThreadPool(2)) {
            var results = pool.invokeAll(List.of(buy, buy));
            assertEquals(1, (results.get(0).get() ? 1 : 0) + (results.get(1).get() ? 1 : 0));
        }
        assertEquals(1, queryInt("SELECT reserved FROM inventory WHERE product_id = " + product));
    }

    @Test
    void failureRollsBackEverything() throws Exception {
        long product = productWithStock(5);
        assertThrows(IllegalStateException.class, () -> transactions.inTransaction(c -> {
            new InventoryRepository().reserve(c, product, 2);
            throw new IllegalStateException("crash in the middle of checkout");
        }));
        assertEquals(0, queryInt("SELECT reserved FROM inventory WHERE product_id = " + product));
    }

    @Test
    void deadlockIsRetriedThenGivenUp() throws Exception {
        AtomicInteger attempts = new AtomicInteger();
        transactions.inTransaction(c -> {
            if (attempts.incrementAndGet() == 1) {
                throw new SQLException("simulated", "40P01");
            }
            return null;
        });
        assertEquals(2, attempts.get());

        attempts.set(0);
        assertThrows(SQLException.class, () -> transactions.inTransaction(c -> {
            attempts.incrementAndGet();
            throw new SQLException("simulated", "40001");
        }));
        assertEquals(3, attempts.get());
    }

    @Test
    void idempotencyKeyIsUniquePerUser() throws Exception {
        long first = user();
        long second = user();
        String key = UUID.randomUUID().toString();
        order(first, key);
        order(second, key);
        SQLException duplicate = assertThrows(SQLException.class, () -> order(first, key));
        assertEquals("23505", duplicate.getSQLState());
    }

    private static long productWithStock(int quantity) throws SQLException {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return transactions.inTransaction(c -> {
            long chip = insert(c, "INSERT INTO gpu_chips (vendor_id, model, architecture) "
                    + "VALUES (1, '" + id + "', 'test') RETURNING id");
            long brand = insert(c, "INSERT INTO brands (name) VALUES ('" + id + "') RETURNING id");
            long product = insert(c, "INSERT INTO products (sku, name, price, chip_id, brand_id, warranty_months) "
                    + "VALUES ('" + id + "', 'card', 1000, " + chip + ", " + brand + ", 36) RETURNING id");
            insert(c, "INSERT INTO inventory (product_id, on_hand) VALUES (" + product + ", " + quantity
                    + ") RETURNING product_id");
            return product;
        });
    }

    private static long user() throws SQLException {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return transactions.inTransaction(c -> insert(c, "INSERT INTO users (username, email, password_hash) "
                + "VALUES ('" + id + "', '" + id + "@example.test', 'x') RETURNING id"));
    }

    private static void order(long userId, String key) throws SQLException {
        transactions.inTransaction(c -> insert(c, "INSERT INTO orders (user_id, status, total, shipping_address, "
                + "idempotency_key, recipient_name, recipient_phone, payment_method) VALUES (" + userId
                + ", 'CONFIRMED', 1000, 'addr', '" + key + "', 'n', '0900000000', 'COD') RETURNING id"));
    }

    private static long insert(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getLong(1);
        }
    }

    private static int queryInt(String sql) throws SQLException {
        return transactions.inTransaction(c -> (int) insert(c, sql));
    }
}
