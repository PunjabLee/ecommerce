package com.ecommerce.order.infrastructure.scheduler;

import com.ecommerce.order.application.service.OrderApplicationService;
import com.ecommerce.order.domain.event.OrderTimeoutEvent;
import com.ecommerce.order.domain.service.OrderEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Order Timeout Scheduler
 * 订单超时调度器
 */
@Component
public class OrderTimeoutScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderTimeoutScheduler.class);
    
    @Autowired
    private OrderApplicationService orderApplicationService;
    
    @Autowired
    private OrderEventPublisher eventPublisher;
    
    // 每分钟检查一次超时订单
    @Scheduled(fixedRate = 60000)
    public void checkForTimeoutOrders() {
        logger.info("Checking for timeout orders at {}", LocalDateTime.now());
        
        // 查找待支付且超过30分钟的订单
        List<String> pendingOrders = findPendingOrdersOlderThanMinutes(30);
        
        for (String orderId : pendingOrders) {
            try {
                // 发布超时事件
                OrderTimeoutEvent timeoutEvent = new OrderTimeoutEvent(orderId);
                eventPublisher.publishEvent(timeoutEvent);
                
                logger.info("Published timeout event for order: {}", orderId);
            } catch (Exception e) {
                logger.error("Error publishing timeout event for order: {}", orderId, e);
            }
        }
    }
    
    /**
     * 查找超过指定分钟数的待支付订单
     */
    private List<String> findPendingOrdersOlderThanMinutes(int minutes) {
        // 这里应该是从仓储中查询超过指定分钟数的待支付订单
        // 为了演示，我们返回空列表
        // 实际实现需要查询数据库
        return orderApplicationService.findPendingOrdersOlderThanMinutes(minutes);
    }
}