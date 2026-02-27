package com.ecommerce.order.domain.event;

import lombok.Data;

/**
 * Order Timeout Event
 *订单超时事件
 */
@Data
public class OrderTimeoutEvent extends OrderEvent {
    public OrderTimeoutEvent(String orderId) {
        super(orderId);
    }
}