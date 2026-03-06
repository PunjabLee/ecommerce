package com.ecommerce.order.domain.event.template;

import com.ecommerce.order.domain.event.subscription.EventSubscriptionRule;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;
import java.util.UUID;

/**
 * Event Subscription Template
 * 事件订阅模板
 * 
 * Reusable templates for event subscription configurations
 */
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class EventSubscriptionTemplate {
    
    @EqualsAndHashCode.Include
    private final String templateId;
    private final String templateName;
    private final String description;
    private final EventSubscriptionRule templateRule;
    private final Map<String, Object> templateParameters;
    private final boolean isPublic;
    private final String createdBy;
    private final long createdAt;
    
    public EventSubscriptionTemplate(String templateName, String description,
                                   EventSubscriptionRule templateRule,
                                   Map<String, Object> templateParameters,
                                   boolean isPublic, String createdBy) {
        this.templateId = generateTemplateId();
        this.templateName = templateName;
        this.description = description;
        this.templateRule = templateRule;
        this.templateParameters = templateParameters;
        this.isPublic = isPublic;
        this.createdBy = createdBy;
        this.createdAt = System.currentTimeMillis();
    }
    
    /**
     * Apply template to create new subscription rule
     */
    public EventSubscriptionRule applyTemplate(String instanceName, Map<String, Object> parameters) {
        // Merge template parameters with instance parameters
        Map<String, Object> mergedParams = new java.util.HashMap<>(templateParameters);
        if (parameters != null) {
            mergedParams.putAll(parameters);
        }
        
        // Create new rule based on template
        return new EventSubscriptionRule(
                generateRuleId(),
                instanceName,
                templateRule.getDescription(),
                templateRule.getEventTypePattern(),
                templateRule.getSourcePattern(),
                templateRule.getFilterCriteria(),
                templateRule.getTargetHandlers(),
                templateRule.getMode(),
                templateRule.isEnabled(),
                templateRule.getPriority(),
                mergedParams
        );
    }
    
    private String generateTemplateId() {
        return "TEMPLATE_" + UUID.randomUUID().toString().replace("-", "").toUpperCase().substring(0, 16);
    }
    
    private String generateRuleId() {
        return "RULE_" + UUID.randomUUID().toString().replace("-", "").toUpperCase().substring(0, 16);
    }
}