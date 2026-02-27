package com.ecommerce.order.infrastructure.statemachine;

import com.ecommerce.order.domain.model.OrderStatus;

/**
 * Order States for State Machine
 * 订单状态机状态
 */
public enum OrderStates {
    PENDING(OrderStatus.PENDING),
    PAID(OrderStatus.PAID),
    SHIPPED(OrderStatus.SHIPPED),
    DELIVERED(OrderStatus.DELIVERED),
    CANCELLED(OrderStatus.CANCELLED);

    private final OrderStatus orderStatus;

    OrderStates(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }
}