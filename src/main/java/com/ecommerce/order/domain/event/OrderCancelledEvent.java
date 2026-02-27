package com.ecommerce.order.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Order Cancelled Event
 *订单取消事件
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCancelledEvent extends OrderEvent {
    private String cancellationReason;
    
    public OrderCancelledEvent(String orderId, String cancellationReason) {
        super(orderId);
        this.cancellationReason = cancellationReason;
    }
}