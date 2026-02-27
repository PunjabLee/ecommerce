package com.ecommerce.order.infrastructure.persistence.mapper;

import com.ecommerce.order.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.order.infrastructure.persistence.entity.OrderItemEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * Order MyBatis Mapper
 * MyBatis映射器：订单数据访问
 */
@Mapper
public interface OrderMapper {
    
    /**
     * 插入订单
     */
    @Insert("INSERT INTO orders(order_id, customer_id, status, total_amount, shipping_address, " +
            "created_at, updated_at, paid_at, shipped_at, delivered_at) " +
            "VALUES(#{orderId}, #{customerId}, #{status}, #{totalAmount}, #{shippingAddress}, " +
            "#{createdAt}, #{updatedAt}, #{paidAt}, #{shippedAt}, #{deliveredAt})")
    void insertOrder(OrderEntity order);
    
    /**
     * 更新订单
     */
    @Update("UPDATE orders SET status = #{status}, total_amount = #{totalAmount}, " +
            "shipping_address = #{shippingAddress}, updated_at = #{updatedAt}, " +
            "paid_at = #{paidAt}, shipped_at = #{shippedAt}, delivered_at = #{deliveredAt} " +
            "WHERE order_id = #{orderId}")
    void updateOrder(OrderEntity order);
    
    /**
     * 根据ID查找订单
     */
    @Select("SELECT * FROM orders WHERE order_id = #{orderId}")
    OrderEntity selectById(String orderId);
    
    /**
     * 根据客户ID查找订单
     */
    @Select("SELECT * FROM orders WHERE customer_id = #{customerId} ORDER BY created_at DESC")
    List<OrderEntity> selectByCustomerId(String customerId);
    
    /**
     * 根据状态查找订单
     */
    @Select("SELECT * FROM orders WHERE status = #{status} ORDER BY created_at DESC")
    List<OrderEntity> selectByStatus(String status);
    
    /**
     * 删除订单
     */
    @Delete("DELETE FROM orders WHERE order_id = #{orderId}")
    void deleteById(String orderId);
    
    /**
     * 检查订单是否存在
     */
    @Select("SELECT COUNT(*) FROM orders WHERE order_id = #{orderId}")
    int existsById(String orderId);
    
    /**
     * 插入订单项
     */
    @Insert("INSERT INTO order_items(order_id, product_id, product_name, quantity, unit_price, subtotal) " +
            "VALUES(#{orderId}, #{productId}, #{productName}, #{quantity}, #{unitPrice}, #{subtotal})")
    void insertOrderItem(OrderItemEntity orderItem);
    
    /**
     * 根据订单ID查找订单项
     */
    @Select("SELECT * FROM order_items WHERE order_id = #{orderId}")
    List<OrderItemEntity> selectOrderItemsByOrderId(String orderId);
    
    /**
     * 删除订单的所有项
     */
    @Delete("DELETE FROM order_items WHERE order_id = #{orderId}")
    void deleteOrderItemsByOrderId(String orderId);
}