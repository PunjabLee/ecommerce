package com.ecommerce.order.domain.event.handler;

import com.ecommerce.order.domain.event.framework.DomainEvent;

/**
 * Event Handler Interface
 * 事件处理器接口
 * 
 * Generic interface for handling domain events
 */
public interface EventHandler<T extends DomainEvent> {
    
    /**
     * Handle the event
     */
    void handle(T event);
    
    /**
     * Get the event type this handler supports
     */
    Class<T> getEventType();
    
    /**
     * Get handler name/identifier
     */
    String getName();
    
    /**
     * Check if handler can process this event
     */
    default boolean canHandle(DomainEvent event) {
        return getEventType().isInstance(event);
    }
    
    /**
     * Validate event before processing
     */
    default boolean validate(T event) {
        return event != null && event.isValid();
    }
    
    /**
     * Get handler configuration
     */
    default HandlerConfiguration getConfiguration() {
        return new HandlerConfiguration(getName(), true, 0);
    }
    
    /**
     * Handler configuration
     */
    class HandlerConfiguration {
        private final String name;
        private final boolean enabled;
        private final int timeoutSeconds;
        
        public HandlerConfiguration(String name, boolean enabled, int timeoutSeconds) {
            this.name = name;
            this.enabled = enabled;
            this.timeoutSeconds = timeoutSeconds;
        }
        
        // Getters
        public String getName() { return name; }
        public boolean isEnabled() { return enabled; }
        public int getTimeoutSeconds() { return timeoutSeconds; }
    }
}