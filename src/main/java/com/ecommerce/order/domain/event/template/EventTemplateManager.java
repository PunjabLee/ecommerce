package com.ecommerce.order.domain.event.template;

import com.ecommerce.order.domain.event.subscription.EventSubscriptionManager;
import com.ecommerce.order.domain.event.subscription.EventSubscriptionRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Event Template Manager
 * 事件模板管理器
 */
@Service
public class EventTemplateManager {
    
    private final Map<String, EventSubscriptionTemplate> templates = new ConcurrentHashMap<>();
    private final EventSubscriptionManager subscriptionManager;
    
    @Autowired
    public EventTemplateManager(EventSubscriptionManager subscriptionManager) {
        this.subscriptionManager = subscriptionManager;
        initializeDefaultTemplates();
    }
    
    /**
     * Create new template
     */
    public void createTemplate(EventSubscriptionTemplate template) {
        templates.put(template.getTemplateId(), template);
    }
    
    /**
     * Get template by ID
     */
    public EventSubscriptionTemplate getTemplate(String templateId) {
        return templates.get(templateId);
    }
    
    /**
     * Get all templates
     */
    public List<EventSubscriptionTemplate> getAllTemplates() {
        return templates.values().stream().collect(Collectors.toList());
    }
    
    /**
     * Get public templates
     */
    public List<EventSubscriptionTemplate> getPublicTemplates() {
        return templates.values().stream()
                .filter(EventSubscriptionTemplate::isPublic)
                .collect(Collectors.toList());
    }
    
    /**
     * Apply template to create subscription rule
     */
    public EventSubscriptionRule applyTemplate(String templateId, String instanceName, 
                                              Map<String, Object> parameters) {
        EventSubscriptionTemplate template = getTemplate(templateId);
        if (template == null) {
            throw new IllegalArgumentException("Template not found: " + templateId);
        }
        
        EventSubscriptionRule rule = template.applyTemplate(instanceName, parameters);
        subscriptionManager.registerRule(rule);
        return rule;
    }
    
    /**
     * Delete template
     */
    public void deleteTemplate(String templateId) {
        templates.remove(templateId);
    }
    
    /**
     * Initialize default templates
     */
    private void initializeDefaultTemplates() {
        // Create maps and lists for Java 8 compatibility
        Map<String, Object> orderFilterCriteria = new HashMap<>();
        orderFilterCriteria.put("businessType", "order");
        
        List<String> orderHandlers = new ArrayList<>();
        orderHandlers.add("orderEventHandler");
        
        Map<String, Object> orderConfig = new HashMap<>();
        orderConfig.put("retryCount", 3);
        orderConfig.put("timeoutSeconds", 30);
        
        // Order processing template
        EventSubscriptionRule orderRule = new EventSubscriptionRule(
                "ORDER_RULE",
                "Order Processing Template",
                "Template for order processing events",
                "ORDER_.*",
                "order-service",
                orderFilterCriteria,
                orderHandlers,
                EventSubscriptionRule.SubscriptionMode.ASYNCHRONOUS,
                true,
                100,
                orderConfig
        );
        
        Map<String, Object> orderTemplateParams = new HashMap<>();
        orderTemplateParams.put("businessType", "order");
        orderTemplateParams.put("department", "sales");
        
        EventSubscriptionTemplate orderTemplate = new EventSubscriptionTemplate(
                "Order Processing",
                "Template for handling order-related events",
                orderRule,
                orderTemplateParams,
                true,
                "system"
        );
        
        templates.put(orderTemplate.getTemplateId(), orderTemplate);
        
        // Payment processing template
        Map<String, Object> paymentFilterCriteria = new HashMap<>();
        paymentFilterCriteria.put("businessType", "payment");
        
        List<String> paymentHandlers = new ArrayList<>();
        paymentHandlers.add("paymentEventHandler");
        
        Map<String, Object> paymentConfig = new HashMap<>();
        paymentConfig.put("retryCount", 5);
        paymentConfig.put("timeoutSeconds", 60);
        
        EventSubscriptionRule paymentRule = new EventSubscriptionRule(
                "PAYMENT_RULE",
                "Payment Processing Template",
                "Template for payment processing events",
                "PAYMENT_.*",
                "payment-service",
                paymentFilterCriteria,
                paymentHandlers,
                EventSubscriptionRule.SubscriptionMode.SYNCHRONOUS,
                true,
                200,
                paymentConfig
        );
        
        Map<String, Object> paymentTemplateParams = new HashMap<>();
        paymentTemplateParams.put("businessType", "payment");
        paymentTemplateParams.put("department", "finance");
        
        EventSubscriptionTemplate paymentTemplate = new EventSubscriptionTemplate(
                "Payment Processing",
                "Template for handling payment-related events",
                paymentRule,
                paymentTemplateParams,
                true,
                "system"
        );
        
        templates.put(paymentTemplate.getTemplateId(), paymentTemplate);
    }
}