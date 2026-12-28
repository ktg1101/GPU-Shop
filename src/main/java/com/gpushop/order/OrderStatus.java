package com.gpushop.order;

import java.util.EnumSet;
import java.util.Set;

/** Trạng thái đơn của luồng COD. PENDING_PAYMENT và PAID dành cho thanh toán online sau này. */
public enum OrderStatus {
    PENDING_PAYMENT, CONFIRMED, PAID, PACKING, SHIPPED, COMPLETED, CANCELLED, RETURNED;

    public Set<OrderStatus> next() {
        return switch (this) {
            case PENDING_PAYMENT -> EnumSet.of(PAID, CANCELLED);
            case CONFIRMED, PAID -> EnumSet.of(PACKING, CANCELLED);
            case PACKING -> EnumSet.of(SHIPPED, CANCELLED);
            case SHIPPED -> EnumSet.of(COMPLETED, RETURNED);
            case COMPLETED, CANCELLED, RETURNED -> EnumSet.noneOf(OrderStatus.class);
        };
    }

    public boolean canTransitionTo(OrderStatus target) {
        return next().contains(target);
    }
}
