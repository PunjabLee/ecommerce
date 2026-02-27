package com.ecommerce.order.infrastructure.statemachine;

/**
 * Order Events for State Machine
 * 订单状态机事件
 */
public enum OrderEvents {
    PAY,
    SHIP,
    DELIVER,
    CANCEL,
    TIMEOUT
}