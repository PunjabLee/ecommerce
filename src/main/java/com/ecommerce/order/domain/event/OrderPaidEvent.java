package com.ecommerce.order.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Order Paid Event
 *订单支付事件
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderPaidEvent extends OrderEvent {
    private String paymentMethod;
    
    public OrderPaidEvent(String orderId, String paymentMethod) {
        super(orderId);
        this.paymentMethod = paymentMethod;
    }
}