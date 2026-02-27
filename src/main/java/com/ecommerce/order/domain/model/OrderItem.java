package com.ecommerce.order.domain.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * OrderItem Value Object
 * 值对象：订单项
 * 
 * 特点：
 * 1. 不可变性（Immutable）
 * 2. 基于值的相等性比较
 * 3. 没有唯一标识符
 */
@Getter
@EqualsAndHashCode
public class OrderItem {
    
    private final String productId;
    private final String productName;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal subtotal;

    /**
     * 私有构造函数
     */
    private OrderItem(String productId, String productName, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        
        validateInvariants();
    }

    /**
     * 工厂方法：创建订单项
     */
    public static OrderItem create(String productId, String productName, int quantity, BigDecimal unitPrice) {
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID cannot be null or empty");
        }
        
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be null or empty");
        }
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Unit price cannot be null or negative");
        }
        
        return new OrderItem(productId, productName, quantity, unitPrice);
    }

    /**
     * 验证业务不变性
     */
    private void validateInvariants() {
        if (this.subtotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Subtotal cannot be negative");
        }
    }

    /**
     * 创建新的订单项（数量变更）
     */
    public OrderItem withQuantity(int newQuantity) {
        return OrderItem.create(this.productId, this.productName, newQuantity, this.unitPrice);
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "productId='" + productId + '\'' +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }
}