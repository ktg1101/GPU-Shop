package com.gpushop.order;

import com.gpushop.common.Page;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Luồng D. */
public interface OrderService {
    record OrderSummary(long id, OrderStatus status, BigDecimal total, Instant createdAt) {
    }

    record OrderLine(long productId, String sku, String productName, BigDecimal unitPrice, int quantity) {
    }

    record OrderView(OrderSummary summary, String recipientName, String recipientPhone, String shippingAddress,
                     List<OrderLine> lines) {
    }

    /** Luôn lọc theo userId để không xem được đơn của người khác. */
    Optional<OrderView> findForUser(long userId, long orderId) throws SQLException;

    Page<OrderSummary> listForUser(long userId, int page) throws SQLException;

    /** status null là tất cả. */
    Page<OrderSummary> listForAdmin(OrderStatus status, int page) throws SQLException;

    /** Ném ConflictException khi đơn không còn ở trạng thái expected. */
    void changeStatus(long orderId, OrderStatus expected, OrderStatus target, long adminId) throws SQLException;
}
