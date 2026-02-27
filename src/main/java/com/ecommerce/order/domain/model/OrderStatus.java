package com.ecommerce.order.domain.model;

/**
 * OrderStatus Enum
 * 枚举：订单状态
 */
public enum OrderStatus {
    /**
     * 待支付
     */
    PENDING("待支付"),
    
    /**
     * 已支付
     */
    PAID("已支付"),
    
    /**
     * 已发货
     */
    SHIPPED("已发货"),
    
    /**
     * 已收货
     */
    DELIVERED("已收货"),
    
    /**
     * 已取消
     */
    CANCELLED("已取消");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 检查是否可以支付
     */
    public boolean canBePaid() {
        return this == PENDING;
    }

    /**
     * 检查是否可以发货
     */
    public boolean canBeShipped() {
        return this == PAID;
    }

    /**
     * 检查是否可以确认收货
     */
    public boolean canBeDelivered() {
        return this == SHIPPED;
    }

    /**
     * 检查是否可以取消
     */
    public boolean canBeCancelled() {
        return this == PENDING || this == PAID;
    }

    @Override
    public String toString() {
        return this.name() + "(" + description + ")";
    }
}