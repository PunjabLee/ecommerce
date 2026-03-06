package com.ecommerce.order.domain.event.subscription;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * Event Subscription Rule
 * 事件订阅规则
 * 
 * Defines how events should be routed and processed
 */
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class EventSubscriptionRule {
    
    @EqualsAndHashCode.Include
    private final String ruleId;
    private final String ruleName;
    private final String description;
    private final String eventTypePattern;  // Regex pattern for event types
    private final String sourcePattern;      // Regex pattern for sources
    private final Map<String, Object> filterCriteria;
    private final List<String> targetHandlers;  // Handler bean names
    private final SubscriptionMode mode;
    private final boolean enabled;
    private final int priority;
    private final Map<String, Object> configuration;
    
    public enum SubscriptionMode {
        SYNCHRONOUS,    //同步处理
        ASYNCHRONOUS,   //异步处理
        FIRE_AND_FORGET // 发送后不管
    }
    
    public EventSubscriptionRule(String ruleId, String ruleName, String description,
                                String eventTypePattern, String sourcePattern,
                                Map<String, Object> filterCriteria, List<String> targetHandlers,
                                SubscriptionMode mode, boolean enabled, int priority,
                                Map<String, Object> configuration) {
        this.ruleId = ruleId;
        this.ruleName = ruleName;
        this.description = description;
        this.eventTypePattern = eventTypePattern;
        this.sourcePattern = sourcePattern;
        this.filterCriteria = filterCriteria;
        this.targetHandlers = targetHandlers;
        this.mode = mode;
        this.enabled = enabled;
        this.priority = priority;
        this.configuration = configuration;
    }
    
    /**
     * Check if this rule matches the given event
     */
    public boolean matches(EventContext context) {
        if (!enabled) {
            return false;
        }
        
        // Check event type pattern
        if (eventTypePattern != null && !eventTypePattern.isEmpty()) {
            if (!context.getEventType().matches(eventTypePattern)) {
                return false;
            }
        }
        
        // Check source pattern
        if (sourcePattern != null && !sourcePattern.isEmpty()) {
            if (!context.getSource().matches(sourcePattern)) {
                return false;
            }
        }
        
        // Check filter criteria
        if (filterCriteria != null && !filterCriteria.isEmpty()) {
            Map<String, Object> eventMetadata = context.getMetadata();
            for (Map.Entry<String, Object> criterion : filterCriteria.entrySet()) {
                Object eventValue = eventMetadata.get(criterion.getKey());
                if (eventValue == null || !eventValue.equals(criterion.getValue())) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    /**
     * Event context for matching
     */
    @Data
    public static class EventContext {
        private final String eventType;
        private final String source;
        private final Map<String, Object> metadata;
        private final Object payload;
    }
}