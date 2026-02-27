package com.ecommerce.order.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Base Order Event
 *订单基础事件
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public abstract class OrderEvent {
    protected String orderId;
    protected LocalDateTime timestamp;
    
    public OrderEvent(String orderId) {
        this.orderId = orderId;
        this.timestamp = LocalDateTime.now();
    }
}