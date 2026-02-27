package com.ecommerce.order.domain.service;

import com.ecommerce.order.domain.event.OrderEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

/**
 * Order Event Publisher
 * 订单事件发布服务
 */
@Service
public class OrderEventPublisher {
    
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    
    public void publishEvent(OrderEvent event) {
        eventPublisher.publishEvent(event);
    }
}