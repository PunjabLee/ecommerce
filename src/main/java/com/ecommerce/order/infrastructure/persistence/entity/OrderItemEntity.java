package com.ecommerce.order.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * OrderItem Data Entity
 * 数据实体：订单项（与数据库表映射）
 */
@Data
public class OrderItemEntity {
    private Long id;
    private String orderId;
    private String productId;
    private String productName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}