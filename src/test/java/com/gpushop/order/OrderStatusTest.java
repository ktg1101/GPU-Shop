package com.gpushop.order;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OrderStatusTest {
    @Test
    void codHappyPath() {
        assertTrue(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.PACKING));
        assertTrue(OrderStatus.PACKING.canTransitionTo(OrderStatus.SHIPPED));
        assertTrue(OrderStatus.SHIPPED.canTransitionTo(OrderStatus.COMPLETED));
    }

    @Test
    void cannotCancelAfterShippingOrLeaveFinalStates() {
        assertFalse(OrderStatus.SHIPPED.canTransitionTo(OrderStatus.CANCELLED));
        assertTrue(OrderStatus.SHIPPED.canTransitionTo(OrderStatus.RETURNED));
        assertTrue(OrderStatus.CANCELLED.next().isEmpty());
        assertTrue(OrderStatus.RETURNED.next().isEmpty());
    }
}
