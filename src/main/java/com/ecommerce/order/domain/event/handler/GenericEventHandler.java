package com.ecommerce.order.domain.event.handler;

import com.ecommerce.order.domain.event.framework.DomainEvent;
import com.ecommerce.order.domain.event.framework.GenericEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Generic Event Handler Example
 * 通用事件处理器示例
 * 
 * Demonstrates how to create configurable event handlers
 */
@Component("genericEventHandler")
public class GenericEventHandler implements EventHandler<GenericEvent> {
    
    private static final Logger logger = LoggerFactory.getLogger(GenericEventHandler.class);
    
    @Override
    public void handle(GenericEvent event) {
        logger.info("Handling generic event: {} from source: {}", 
                   event.getEventType(), event.getSource());
        
        // Process event based on type
        switch (event.getEventType()) {
            case "USER_LOGIN":
                handleUserLogin(event);
                break;
            case "ORDER_CREATED":
                handleOrderCreated(event);
                break;
            case "PAYMENT_PROCESSED":
                handlePaymentProcessed(event);
                break;
            default:
                logger.info("Unhandled event type: {}", event.getEventType());
        }
    }
    
    @Override
    public Class<GenericEvent> getEventType() {
        return GenericEvent.class;
    }
    
    @Override
    public String getName() {
        return "genericEventHandler";
    }
    
    private void handleUserLogin(GenericEvent event) {
        logger.info("Processing user login event for user: {}", 
                   event.getPayloadAsMap().get("username"));
        // Business logic for user login
    }
    
    private void handleOrderCreated(GenericEvent event) {
        logger.info("Processing order created event for order: {}", 
                   event.getPayloadAsMap().get("orderId"));
        // Business logic for order creation
    }
    
    private void handlePaymentProcessed(GenericEvent event) {
        logger.info("Processing payment processed event for payment: {}", 
                   event.getPayloadAsMap().get("paymentId"));
        // Business logic for payment processing
    }
}