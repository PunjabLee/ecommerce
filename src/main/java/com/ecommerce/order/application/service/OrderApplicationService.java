package com.ecommerce.order.application.service;

import com.ecommerce.order.application.dto.CreateOrderRequest;
import com.ecommerce.order.application.dto.OrderResponse;
import com.ecommerce.order.domain.event.OrderCreatedEvent;
import com.ecommerce.order.domain.event.OrderTimeoutEvent;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderItem;
import com.ecommerce.order.domain.model.OrderStatus;
import com.ecommerce.order.domain.repository.OrderRepository;
import com.ecommerce.order.domain.service.OrderEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Order Application Service
 * 应用服务：订单应用服务
 * 
 * 职责：
 * 1. 协调领域对象和仓储
 * 2. 处理事务边界
 * 3. DTO与领域对象转换
 * 4. 业务用例编排
 */
@Service
@Transactional
public class OrderApplicationService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderEventPublisher eventPublisher;

    /**
     * 创建订单
     */
    public OrderResponse createOrder(CreateOrderRequest request) {
        // 转换DTO到领域对象
        List<OrderItem> orderItems = request.getOrderItems().stream()
                .map(item -> OrderItem.create(
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .collect(Collectors.toList());
        
        // 创建订单聚合根
        Order order = Order.createOrder(
                request.getCustomerId(),
                orderItems,
                request.getShippingAddress()
        );
        
        // 保存到仓储
        orderRepository.save(order);
        
        // 发布订单创建事件
        
        // 转换为响应DTO
        return toOrderResponse(order);
    }
    
    /**
     * 支付订单
     */
    public OrderResponse payOrder(String orderId, String paymentMethod) {
        Order order = getOrderOrThrow(orderId);
        order.pay(paymentMethod);
        orderRepository.save(order);
        
        // 发布支付事件
        // TODO: Implement event publishing
        
        return toOrderResponse(order);
    }
    
    /**
     * 发货订单
     */
    public OrderResponse shipOrder(String orderId, String trackingNumber) {
        Order order = getOrderOrThrow(orderId);
        order.ship(trackingNumber);
        orderRepository.save(order);
        
        // 发布发货事件
        // TODO: Implement event publishing
        
        
        return toOrderResponse(order);
    }
    
    /**
     * 确认收货
     */
    public OrderResponse deliverOrder(String orderId) {
        Order order = getOrderOrThrow(orderId);
        order.deliver();
        orderRepository.save(order);
        
        // 发布收货事件
        // TODO: Implement event publishing
        
        return toOrderResponse(order);
    }
    
    /**
     * 取消订单
     */
    public OrderResponse cancelOrder(String orderId) {
        Order order = getOrderOrThrow(orderId);
        order.cancel();
        orderRepository.save(order);
        
        // 发布取消事件
        // TODO: Implement event publishing
        
        return toOrderResponse(order);
    }
    
    /**
     * 根据ID获取订单
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(String orderId) {
        Order order = getOrderOrThrow(orderId);
        return toOrderResponse(order);
    }
    
    /**
     * 根据客户ID获取订单列表
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomerId(String customerId) {
        List<Order> orders = orderRepository.findByCustomerId(customerId);
        return orders.stream()
                .map(this::toOrderResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据状态获取订单列表
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(String status) {
        List<Order> orders = orderRepository.findByStatus(status);
        return orders.stream()
                .map(this::toOrderResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 删除订单
     */
    public void deleteOrder(String orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new IllegalArgumentException("Order not found: " + orderId);
        }
        orderRepository.delete(orderId);
    }
    
    /**
     * 查找超过指定分钟数的待支付订单
     */
    @Transactional(readOnly = true)
    public List<String> findPendingOrdersOlderThanMinutes(int minutes) {
        // 从仓储获取所有待支付订单
        List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING.name());
        
        // 过滤出超过指定分钟数的订单
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(minutes);
        return pendingOrders.stream()
                .filter(order -> order.getCreatedAt().isBefore(cutoffTime))
                .map(Order::getOrderId)
                .collect(Collectors.toList());
    }
    
    /**
     * 处理订单超时
     */
    @Transactional
    public void handleOrderTimeout(String orderId) {
        Order order = getOrderOrThrow(orderId);
        
        // 如果订单仍处于待支付状态，则取消它
        if (order.getStatus() == OrderStatus.PENDING) {
            order.cancel();
            orderRepository.save(order);
            
            // 发布取消事件
            // TODO: Implement event publishing
        }
    }
    
    /**
     * 获取订单或抛出异常
     */
    private Order getOrderOrThrow(String orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        return orderOpt.orElseThrow(() -> 
            new IllegalArgumentException("Order not found: " + orderId)
        );
    }
    
    /**
     * 转换为响应DTO
     */
    private OrderResponse toOrderResponse(Order order) {
        OrderResponse response = new OrderResponse(); 
        response.setOrderId(order.getOrderId());
        response.setCustomerId(order.getCustomerId());
        response.setStatus(order.getStatus().name());
        response.setTotalAmount(order.getTotalAmount());
        response.setShippingAddress(order.getShippingAddress());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());
        response.setPaidAt(order.getPaidAt());
        response.setShippedAt(order.getShippedAt());
        response.setDeliveredAt(order.getDeliveredAt());
        
        List<OrderResponse.OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(item -> {
                    OrderResponse.OrderItemResponse itemResponse = new OrderResponse.OrderItemResponse();
                    itemResponse.setProductId(item.getProductId());
                    itemResponse.setProductName(item.getProductName());
                    itemResponse.setQuantity(item.getQuantity());
                    itemResponse.setUnitPrice(item.getUnitPrice());
                    itemResponse.setSubtotal(item.getSubtotal());
                    return itemResponse;
                })
                .collect(Collectors.toList());
        
        response.setOrderItems(itemResponses);
        return response;
    }
}