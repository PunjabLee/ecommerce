package com.ecommerce.order.domain.model;

import com.ecommerce.order.domain.event.OrderItemEvent;
import com.ecommerce.order.domain.event.OrderPaidEvent;
import com.ecommerce.order.domain.event.OrderShippedEvent;
import com.ecommerce.order.domain.event.OrderDeliveredEvent;
import com.ecommerce.order.domain.event.OrderCancelledEvent;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Order Aggregate Root
 * 聚合根：订单
 * 
 * DDD设计原则：
 * 1. 封装核心业务逻辑
 * 2. 通过行为方法改变状态，不暴露setter
 * 3. 保证业务不变性
 * 4. 聚合根是外部访问的唯一入口
 */
@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Order {
    
    @EqualsAndHashCode.Include
    private final String orderId;
    
    private final String customerId;
    private final List<OrderItem> orderItems;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime paidAt;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;

    // 私有构造函数，强制通过工厂方法创建
    private Order(String orderId, String customerId, List<OrderItem> orderItems, 
                  String shippingAddress) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.orderItems = orderItems;
        this.shippingAddress = shippingAddress;
        this.status = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        calculateTotalAmount();
        
        // 验证业务不变性
        validateInvariants();
    }

    /**
     * 工厂方法：创建新订单
     * @param customerId 客户ID
     * @param orderItems 订单项列表
     * @param shippingAddress 收货地址
     * @return Order实例
     */
    public static Order createOrder(String customerId, List<OrderItem> orderItems, 
                                  String shippingAddress) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID cannot be null or empty");
        }
        
        if (orderItems == null || orderItems.isEmpty()) {
            throw new IllegalArgumentException("Order items cannot be null or empty");
        }
        
        if (shippingAddress == null || shippingAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Shipping address cannot be null or empty");
        }
        
        String orderId = generateOrderId();
        return new Order(orderId, customerId, orderItems, shippingAddress);
    }

    /**
     * 行为方法：支付订单
     * @param paymentMethod 支付方式
     */
    public void pay(String paymentMethod) {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be paid");
        }
        
        this.status = OrderStatus.PAID;
        this.paidAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 行为方法：发货
     * @param trackingNumber 物流单号
     */
    public void ship(String trackingNumber) {
        if (this.status != OrderStatus.PAID) {
            throw new IllegalStateException("Only paid orders can be shipped");
        }
        
        this.status = OrderStatus.SHIPPED;
        this.shippedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 行为方法：确认收货
     */
    public void deliver() {
        if (this.status != OrderStatus.SHIPPED) {
            throw new IllegalStateException("Only shipped orders can be delivered");
        }
        
        this.status = OrderStatus.DELIVERED;
        this.deliveredAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 行为方法：取消订单
     */
    public void cancel() {
        if (this.status == OrderStatus.SHIPPED || this.status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel shipped or delivered orders");
        }
        
        this.status = OrderStatus.CANCELLED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 行为方法：添加订单项
     * @param orderItem 订单项
     */
    public void addOrderItem(OrderItem orderItem) {
        if (orderItem == null) {
            throw new IllegalArgumentException("Order item cannot be null");
        }
        
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Can only add items to pending orders");
        }
        
        this.orderItems.add(orderItem);
        calculateTotalAmount();
        this.updatedAt = LocalDateTime.now();
        validateInvariants();
    }

    /**
     * 行为方法：移除订单项
     * @param productId 商品ID
     */
    public void removeOrderItem(String productId) {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID cannot be null");
        }
        
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException("Can only remove items from pending orders");
        }
        
        boolean removed = this.orderItems.removeIf(item -> item.getProductId().equals(productId));
        if (removed) {
            calculateTotalAmount();
            this.updatedAt = LocalDateTime.now();
            validateInvariants();
        }
    }

    /**
     * 行为方法：更新收货地址
     * @param newAddress 新地址
     */
    public void updateShippingAddress(String newAddress) {
        if (newAddress == null || newAddress.trim().isEmpty()) {
            throw new IllegalArgumentException("Shipping address cannot be null or empty");
        }
        
        if (this.status == OrderStatus.SHIPPED || this.status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot update shipping address for shipped or delivered orders");
        }
        
        this.shippingAddress = newAddress;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 计算订单总金额
     */
    private void calculateTotalAmount() {
        this.totalAmount = this.orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 验证业务不变性
     */
    private void validateInvariants() {
        // 不变性：订单总金额不能为负
        if (this.totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalStateException("Order total amount cannot be negative");
        }
        
        // 不变性：订单项不能为空
        if (this.orderItems.isEmpty()) {
            throw new IllegalStateException("Order must have at least one item");
        }
        
        // 不变性：每个订单项的数量必须大于0
        for (OrderItem item : this.orderItems) {
            if (item.getQuantity() <= 0) {
                throw new IllegalStateException("Order item quantity must be greater than 0");
            }
        }
    }

    /**
     * 生成订单ID
     */
    private static String generateOrderId() {
        return "ORDER_" + UUID.randomUUID().toString().replace("-", "").toUpperCase().substring(0, 16);
    }

    /**
     * 获取订单项数量
     */
    public int getItemCount() {
        return this.orderItems.size();
    }

    /**
     * 获取商品总数量
     */
    public int getTotalProductQuantity() {
        return this.orderItems.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", status=" + status +
                ", totalAmount=" + totalAmount +
                ", itemCount=" + getItemCount() +
                '}';
    }
}