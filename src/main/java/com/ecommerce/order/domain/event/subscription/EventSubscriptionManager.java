package com.ecommerce.order.domain.event.subscription;

import com.ecommerce.order.domain.event.framework.DomainEvent;
import com.ecommerce.order.domain.event.handler.EventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Event Subscription Manager
 * 事件订阅管理器
 * 
 * Manages event subscriptions and routing
 */
@Service
public class EventSubscriptionManager {
    
    private static final Logger logger = LoggerFactory.getLogger(EventSubscriptionManager.class);
    
    private final Map<String, EventSubscriptionRule> subscriptionRules = new ConcurrentHashMap<>();
    private final Map<String, List<String>> eventTypeHandlers = new ConcurrentHashMap<>();
    private final ApplicationContext applicationContext;
    private final ThreadPoolTaskExecutor taskExecutor;
    
    @Autowired
    public EventSubscriptionManager(ApplicationContext applicationContext, ThreadPoolTaskExecutor taskExecutor) {
        this.applicationContext = applicationContext;
        this.taskExecutor = taskExecutor;
        initializeDefaultRules();
    }
    
    /**
     * Register a new subscription rule
     */
    public void registerRule(EventSubscriptionRule rule) {
        subscriptionRules.put(rule.getRuleId(), rule);
        logger.info("Registered subscription rule: {}", rule.getRuleName());
    }
    
    /**
     * Remove a subscription rule
     */
    public void removeRule(String ruleId) {
        EventSubscriptionRule removed = subscriptionRules.remove(ruleId);
        if (removed != null) {
            logger.info("Removed subscription rule: {}", removed.getRuleName());
        }
    }
    
    /**
     * Update existing subscription rule
     */
    public void updateRule(EventSubscriptionRule rule) {
        subscriptionRules.put(rule.getRuleId(), rule);
        logger.info("Updated subscription rule: {}", rule.getRuleName());
    }
    
    /**
     * Get all subscription rules
     */
    public List<EventSubscriptionRule> getAllRules() {
        return new ArrayList<>(subscriptionRules.values());
    }
    
    /**
     * Get rule by ID
     */
    public Optional<EventSubscriptionRule> getRule(String ruleId) {
        return Optional.ofNullable(subscriptionRules.get(ruleId));
    }
    
    /**
     * Route event to appropriate handlers
     */
    public void routeEvent(DomainEvent event) {
        String eventType = event.getEventType();
        String source = event.getSource();
        Map<String, Object> metadata = event.getMetadata();
        
        EventSubscriptionRule.EventContext context = 
            new EventSubscriptionRule.EventContext(eventType, source, metadata, event);
        
        // Find matching rules
        List<EventSubscriptionRule> matchingRules = subscriptionRules.values().stream()
                .filter(rule -> rule.matches(context))
                .sorted(Comparator.comparingInt(EventSubscriptionRule::getPriority).reversed())
                .collect(Collectors.toList());
        
        if (matchingRules.isEmpty()) {
            logger.debug("No matching rules found for event: {}", eventType);
            return;
        }
        
        // Process each matching rule
        for (EventSubscriptionRule rule : matchingRules) {
            processRule(rule, event);
        }
    }
    
    /**
     * Process a single rule
     */
    private void processRule(EventSubscriptionRule rule, DomainEvent event) {
        if (!rule.isEnabled()) {
            return;
        }
        
        List<String> handlerNames = rule.getTargetHandlers();
        if (handlerNames == null || handlerNames.isEmpty()) {
            logger.warn("Rule {} has no target handlers configured", rule.getRuleName());
            return;
        }
        
        for (String handlerName : handlerNames) {
            try {
                EventHandler<?> handler = (EventHandler<?>) applicationContext.getBean(handlerName);
                if (handler.canHandle(event)) {
                    executeHandler(handler, event, rule.getMode());
                }
            } catch (Exception e) {
                logger.error("Error executing handler {} for rule {}: {}", 
                           handlerName, rule.getRuleName(), e.getMessage(), e);
            }
        }
    }
    
    /**
     * Execute handler based on mode
     */
    @SuppressWarnings("unchecked")
    private <T extends DomainEvent> void executeHandler(EventHandler<T> handler, DomainEvent event, 
                                                       EventSubscriptionRule.SubscriptionMode mode) {
        T typedEvent = (T) event;
        
        switch (mode) {
            case SYNCHRONOUS:
                handler.handle(typedEvent);
                break;
            case ASYNCHRONOUS:
                // Execute in separate thread
                new Thread(() -> handler.handle(typedEvent)).start();
                break;
            case FIRE_AND_FORGET:
                // Execute asynchronously without waiting
                taskExecutor.execute(() -> handler.handle(typedEvent));
                break;
        }
    }
    
    /**
     * Initialize default rules
     */
    private void initializeDefaultRules() {
        // Add default rules here if needed
        logger.info("Initialized event subscription manager with {} default rules", 
                   subscriptionRules.size());
    }
    
    /**
     * Get handlers for specific event type
     */
    public List<String> getHandlersForEventType(String eventType) {
        return eventTypeHandlers.getOrDefault(eventType, Collections.emptyList());
    }
    
    /**
     * Add handler for event type
     */
    public void addHandlerForEventType(String eventType, String handlerName) {
        eventTypeHandlers.computeIfAbsent(eventType, k -> new ArrayList<>()).add(handlerName);
    }
}