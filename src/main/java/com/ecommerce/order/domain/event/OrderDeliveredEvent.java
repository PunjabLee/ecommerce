package com.ecommerce.order.domain.event;

/**
 * Order Delivered Event
 *订单收货事件
 */
public class OrderDeliveredEvent extends OrderEvent {
    public OrderDeliveredEvent(String orderId) {
        super(orderId);
    }
}