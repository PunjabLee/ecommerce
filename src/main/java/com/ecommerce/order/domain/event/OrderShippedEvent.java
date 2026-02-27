package com.ecommerce.order.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Order Shipped Event
 *订单发货事件
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderShippedEvent extends OrderEvent {
    private String trackingNumber;
    
    public OrderShippedEvent(String orderId, String trackingNumber) {
        super(orderId);
        this.trackingNumber = trackingNumber;
    }
}