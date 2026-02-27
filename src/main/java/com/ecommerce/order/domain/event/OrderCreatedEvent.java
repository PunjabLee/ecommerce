package com.ecommerce.order.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Order Created Event
 *订单创建事件
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderCreatedEvent extends OrderEvent {
    private String customerId;
    private List<OrderItemEvent> orderItems;
    private BigDecimal totalAmount;
    private String shippingAddress;
    
    public OrderCreatedEvent(String orderId, String customerId, List<OrderItemEvent> orderItems, 
                           BigDecimal totalAmount, String shippingAddress) {
        super(orderId);
        this.customerId = customerId;
        this.orderItems = orderItems;
        this.totalAmount = totalAmount;
        this.shippingAddress = shippingAddress;
    }
}