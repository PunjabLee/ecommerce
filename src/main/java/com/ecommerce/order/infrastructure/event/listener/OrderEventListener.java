package com.ecommerce.order.infrastructure.event.listener;

import com.ecommerce.order.application.service.OrderApplicationService;
import com.ecommerce.order.domain.event.*;
import com.ecommerce.order.domain.event.framework.DomainEvent;
import com.ecommerce.order.domain.event.handler.EventHandler;
import com.ecommerce.order.domain.event.subscription.EventSubscriptionManager;
import com.ecommerce.order.infrastructure.statemachine.OrderEvents;
import com.ecommerce.order.infrastructure.statemachine.OrderStateMachineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Order Event Listener
 *订单事件监听器
 * 
 * Handles order-specific events using Spring's event system
 */
@Component
public class OrderEventListener {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventListener.class);

    @Autowired
    private OrderApplicationService orderApplicationService;

    @Autowired
    private OrderStateMachineService stateMachineService;

    /**
     *处理订单创建事件
     */
    @EventListener
    @Async
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        logger.info("Processing OrderCreatedEvent for order: {}", event.getOrderId());
        //这里可以触发后续业务流程，如库存预留等
    }

    /**
     *处理订单支付事件
     */
    @EventListener
    @Async
    public void handleOrderPaidEvent(OrderPaidEvent event) {
        logger.info("Processing OrderPaidEvent for order: {}", event.getOrderId());
        
        // 更新状态机
        stateMachineService.sendEvent(event.getOrderId(), OrderEvents.PAY);
        
        //这里可以触发后续业务流程，如通知库存服务发货等
    }

    /**
     *处理订单发货事件
     */
    @EventListener
    @Async
    public void handleOrderShippedEvent(OrderShippedEvent event) {
        logger.info("Processing OrderShippedEvent for order: {}", event.getOrderId());
        
        // 更新状态机
        stateMachineService.sendEvent(event.getOrderId(), OrderEvents.SHIP);
        
        // 这里可以触发后续业务流程，如通知物流系统等
    }

    /**
     *处理订单收货事件
     */
    @EventListener
    @Async
    public void handleOrderDeliveredEvent(OrderDeliveredEvent event) {
        logger.info("Processing OrderDeliveredEvent for order: {}", event.getOrderId());
        
        // 更新状态机
        stateMachineService.sendEvent(event.getOrderId(), OrderEvents.DELIVER);
        
        // 这里可以触发后续业务流程，如积分奖励、评价提醒等
    }

    /**
     *处理订单取消事件
     */
    @EventListener
    @Async
    public void handleOrderCancelledEvent(OrderCancelledEvent event) {
        logger.info("Processing OrderCancelledEvent for order: {}", event.getOrderId());
        
        // 更新状态机
        stateMachineService.sendEvent(event.getOrderId(), OrderEvents.CANCEL);
        
        //这里可以触发后续业务流程，如释放库存、退款等
    }

    /**
     *处理订单超时事件
     */
    @EventListener
    @Async
    public void handleOrderTimeoutEvent(OrderTimeoutEvent event) {
        logger.info("Processing OrderTimeoutEvent for order: {}", event.getOrderId());
        
        // 更新状态机
        stateMachineService.sendEvent(event.getOrderId(), OrderEvents.TIMEOUT);
        
        //取消订单
        orderApplicationService.handleOrderTimeout(event.getOrderId());
    }
}