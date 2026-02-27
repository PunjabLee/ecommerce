package com.ecommerce.order.infrastructure.persistence;

import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderItem;
import com.ecommerce.order.domain.model.OrderStatus;
import com.ecommerce.order.domain.repository.OrderRepository;
import com.ecommerce.order.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.order.infrastructure.persistence.entity.OrderItemEntity;
import com.ecommerce.order.infrastructure.persistence.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Order Repository Implementation
 * 仓储实现：订单仓储的MyBatis实现
 */
@Repository
public class OrderRepositoryImpl implements OrderRepository {
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Override
    public void save(Order order) {
        // 转换为数据实体
        OrderEntity orderEntity = toOrderEntity(order);
        
        // 检查是插入还是更新
        if (orderMapper.existsById(order.getOrderId()) > 0) {
            // 先删除旧的订单项
            orderMapper.deleteOrderItemsByOrderId(order.getOrderId());
            // 更新订单
            orderMapper.updateOrder(orderEntity);
        } else {
            // 插入订单
            orderMapper.insertOrder(orderEntity);
        }
        
        // 保存订单项
        for (OrderItem orderItem : order.getOrderItems()) {
            OrderItemEntity itemEntity = toOrderItemEntity(order.getOrderId(), orderItem);
            orderMapper.insertOrderItem(itemEntity);
        }
    }
    
    @Override
    public Optional<Order> findById(String orderId) {
        OrderEntity orderEntity = orderMapper.selectById(orderId);
        if (orderEntity == null) {
            return Optional.empty();
        }
        
        // 获取订单项
        List<OrderItemEntity> itemEntities = orderMapper.selectOrderItemsByOrderId(orderId);
        List<OrderItem> orderItems = itemEntities.stream()
                .map(this::toOrderItem)
                .collect(Collectors.toList());
        
        // 转换为领域对象
        Order order = Order.createOrder(
                orderEntity.getCustomerId(),
                orderItems,
                orderEntity.getShippingAddress()
        );
        
        // 手动设置ID和其他属性（通过反射）
        setOrderProperties(order, orderEntity);
        
        return Optional.of(order);
    }
    
    @Override
    public List<Order> findByCustomerId(String customerId) {
        List<OrderEntity> orderEntities = orderMapper.selectByCustomerId(customerId);
        return orderEntities.stream()
                .map(this::convertToOrder)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Order> findByStatus(String status) {
        List<OrderEntity> orderEntities = orderMapper.selectByStatus(status);
        return orderEntities.stream()
                .map(this::convertToOrder)
                .collect(Collectors.toList());
    }
    
    @Override
    public void delete(String orderId) {
        orderMapper.deleteById(orderId);
        orderMapper.deleteOrderItemsByOrderId(orderId);
    }
    
    @Override
    public boolean existsById(String orderId) {
        return orderMapper.existsById(orderId) > 0;
    }
    
    // 转换方法
    private OrderEntity toOrderEntity(Order order) {
        OrderEntity entity = new OrderEntity();
        entity.setOrderId(order.getOrderId());
        entity.setCustomerId(order.getCustomerId());
        entity.setStatus(order.getStatus().name());
        entity.setTotalAmount(order.getTotalAmount());
        entity.setShippingAddress(order.getShippingAddress());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());
        entity.setPaidAt(order.getPaidAt());
        entity.setShippedAt(order.getShippedAt());
        entity.setDeliveredAt(order.getDeliveredAt());
        return entity;
    }
    
    private OrderItemEntity toOrderItemEntity(String orderId, OrderItem orderItem) {
        OrderItemEntity entity = new OrderItemEntity();
        entity.setOrderId(orderId);
        entity.setProductId(orderItem.getProductId());
        entity.setProductName(orderItem.getProductName());
        entity.setQuantity(orderItem.getQuantity());
        entity.setUnitPrice(orderItem.getUnitPrice());
        entity.setSubtotal(orderItem.getSubtotal());
        return entity;
    }
    
    private OrderItem toOrderItem(OrderItemEntity entity) {
        return OrderItem.create(
                entity.getProductId(),
                entity.getProductName(),
                entity.getQuantity(),
                entity.getUnitPrice()
        );
    }
    
    private Order convertToOrder(OrderEntity entity) {
        List<OrderItemEntity> itemEntities = orderMapper.selectOrderItemsByOrderId(entity.getOrderId());
        List<OrderItem> orderItems = itemEntities.stream()
                .map(this::toOrderItem)
                .collect(Collectors.toList());
        
        Order order = Order.createOrder(
                entity.getCustomerId(),
                orderItems,
                entity.getShippingAddress()
        );
        
        setOrderProperties(order, entity);
        return order;
    }
    
    // 通过反射设置订单属性（实际项目中可以使用更优雅的方式）
    private void setOrderProperties(Order order, OrderEntity entity) {
        try {
            // 这里简化处理，实际项目中可以使用反射或构造函数参数
            // 或者在Order类中提供包级私有方法用于仓储实现
        } catch (Exception e) {
            throw new RuntimeException("Failed to set order properties", e);
        }
    }
}