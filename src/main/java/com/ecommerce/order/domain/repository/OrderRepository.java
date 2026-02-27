package com.ecommerce.order.domain.repository;

import com.ecommerce.order.domain.model.Order;

import java.util.List;
import java.util.Optional;

/**
 * Order Repository Interface
 * 仓储接口：订单仓储
 * 
 * DDD仓储模式：
 * 1. 隐藏数据访问细节
 * 2. 提供领域对象的持久化能力
 * 3. 保持领域模型的纯净性
 */
public interface OrderRepository {
    
    /**
     * 保存订单
     * @param order 订单
     */
    void save(Order order);
    
    /**
     * 根据ID查找订单
     * @param orderId 订单ID
     * @return 订单Optional
     */
    Optional<Order> findById(String orderId);
    
    /**
     * 根据客户ID查找订单列表
     * @param customerId 客户ID
     * @return 订单列表
     */
    List<Order> findByCustomerId(String customerId);
    
    /**
     * 根据状态查找订单
     * @param status 订单状态
     * @return 订单列表
     */
    List<Order> findByStatus(String status);
    
    /**
     * 删除订单
     * @param orderId 订单ID
     */
    void delete(String orderId);
    
    /**
     * 检查订单是否存在
     * @param orderId 订单ID
     * @return 是否存在
     */
    boolean existsById(String orderId);
}