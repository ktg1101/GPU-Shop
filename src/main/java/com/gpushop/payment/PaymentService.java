package com.gpushop.payment;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

/** Luồng D. VNPay sẽ thêm phương thức riêng cho callback. */
public interface PaymentService {
    void createPendingCod(Connection connection, long orderId, BigDecimal amount) throws SQLException;

    void markCollected(Connection connection, long orderId) throws SQLException;
}
