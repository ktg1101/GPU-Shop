package com.gpushop.order;

import java.math.BigDecimal;
import java.sql.SQLException;

/** Luồng C. */
public interface CheckoutService {
    record CheckoutRequest(long userId, String idempotencyKey, long addressId, BigDecimal totalSeenByCustomer) {
    }

    sealed interface Result {
        /** Cả đơn mới tạo lẫn đơn đã có với cùng khoá chống trùng. */
        record Placed(long orderId) implements Result {
        }

        record PriceChanged(BigDecimal currentTotal) implements Result {
        }

        record OutOfStock(long productId) implements Result {
        }

        record EmptyCart() implements Result {
        }
    }

    Result placeOrder(CheckoutRequest request) throws SQLException;
}
