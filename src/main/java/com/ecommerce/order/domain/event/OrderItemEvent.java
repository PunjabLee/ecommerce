package com.ecommerce.order.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Order Item Event
 *订单项事件
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemEvent {
    private String productId;
    private String productName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}