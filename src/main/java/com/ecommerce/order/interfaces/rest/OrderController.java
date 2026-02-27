package com.ecommerce.order.interfaces.rest;

import com.ecommerce.order.application.dto.CreateOrderRequest;
import com.ecommerce.order.application.dto.OrderResponse;
import com.ecommerce.order.application.service.OrderApplicationService;
import com.ecommerce.order.infrastructure.lock.DistributedLockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

/**
 * Order REST Controller
 * REST接口：订单控制器
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    @Autowired
    private OrderApplicationService orderApplicationService;
    
    @Autowired
    private DistributedLockService distributedLockService;
    
    /**
     * 创建订单
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        OrderResponse response = orderApplicationService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * 支付订单
     */
    @PostMapping("/{orderId}/pay")
    public ResponseEntity<OrderResponse> payOrder(
            @PathVariable String orderId,
            @RequestParam String paymentMethod) {
        // 使用分布式锁确保并发安全
        String lockKey = "order_pay_lock:" + orderId;
        String lockValue = UUID.randomUUID().toString();
        
        return distributedLockService.executeWithLock(lockKey, lockValue, 30, () -> {
            OrderResponse response = orderApplicationService.payOrder(orderId, paymentMethod);
            return ResponseEntity.ok(response);
        });
    }
    
    /**
     * 发货订单
     */
    @PostMapping("/{orderId}/ship")
    public ResponseEntity<OrderResponse> shipOrder(
            @PathVariable String orderId,
            @RequestParam String trackingNumber) {
        // 使用分布式锁确保并发安全
        String lockKey = "order_ship_lock:" + orderId;
        String lockValue = UUID.randomUUID().toString();
        
        return distributedLockService.executeWithLock(lockKey, lockValue, 30, () -> {
            OrderResponse response = orderApplicationService.shipOrder(orderId, trackingNumber);
            return ResponseEntity.ok(response);
        });
    }
    
    /**
     * 确认收货
     */
    @PostMapping("/{orderId}/deliver")
    public ResponseEntity<OrderResponse> deliverOrder(@PathVariable String orderId) {
        // 使用分布式锁确保并发安全
        String lockKey = "order_deliver_lock:" + orderId;
        String lockValue = UUID.randomUUID().toString();
        
        return distributedLockService.executeWithLock(lockKey, lockValue, 30, () -> {
            OrderResponse response = orderApplicationService.deliverOrder(orderId);
            return ResponseEntity.ok(response);
        });
    }
    
    /**
     * 取消订单
     */
    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable String orderId) {
        // 使用分布式锁确保并发安全
        String lockKey = "order_cancel_lock:" + orderId;
        String lockValue = UUID.randomUUID().toString();
        
        return distributedLockService.executeWithLock(lockKey, lockValue, 30, () -> {
            OrderResponse response = orderApplicationService.cancelOrder(orderId);
            return ResponseEntity.ok(response);
        });
    }
    
    /**
     * 根据ID获取订单
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable String orderId) {
        OrderResponse response = orderApplicationService.getOrderById(orderId);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 根据客户ID获取订单列表
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomerId(@PathVariable String customerId) {
        List<OrderResponse> responses = orderApplicationService.getOrdersByCustomerId(customerId);
        return ResponseEntity.ok(responses);
    }
    
    /**
     * 根据状态获取订单列表
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrderResponse>> getOrdersByStatus(@PathVariable String status) {
        List<OrderResponse> responses = orderApplicationService.getOrdersByStatus(status);
        return ResponseEntity.ok(responses);
    }
    
    /**
     * 删除订单
     */
    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String orderId) {
        orderApplicationService.deleteOrder(orderId);
        return ResponseEntity.noContent().build();
    }
}