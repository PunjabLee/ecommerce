package com.ecommerce.order.interfaces.rest;

import com.ecommerce.order.domain.event.subscription.EventSubscriptionManager;
import com.ecommerce.order.domain.event.subscription.EventSubscriptionRule;
import com.ecommerce.order.interfaces.rest.dto.EventSubscriptionConfigDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Event Configuration Controller
 * 事件配置控制器
 * 
 * REST API for frontend configuration of event subscriptions
 */
@RestController
@RequestMapping("/api/event-config")
public class EventConfigController {
    
    @Autowired
    private EventSubscriptionManager subscriptionManager;
    
    /**
     * Get all subscription rules
     */
    @GetMapping("/rules")
    public ResponseEntity<List<EventSubscriptionConfigDTO>> getAllRules() {
        List<EventSubscriptionConfigDTO> rules = subscriptionManager.getAllRules().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(rules);
    }
    
    /**
     * Get rule by ID
     */
    @GetMapping("/rules/{ruleId}")
    public ResponseEntity<EventSubscriptionConfigDTO> getRule(@PathVariable String ruleId) {
        return subscriptionManager.getRule(ruleId)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Create new subscription rule
     */
    @PostMapping("/rules")
    public ResponseEntity<EventSubscriptionConfigDTO> createRule(@RequestBody EventSubscriptionConfigDTO dto) {
        EventSubscriptionRule rule = fromDTO(dto);
        subscriptionManager.registerRule(rule);
        return ResponseEntity.ok(toDTO(rule));
    }
    
    /**
     * Update existing rule
     */
    @PutMapping("/rules/{ruleId}")
    public ResponseEntity<EventSubscriptionConfigDTO> updateRule(@PathVariable String ruleId,
                                                                @RequestBody EventSubscriptionConfigDTO dto) {
        dto.setRuleId(ruleId);
        EventSubscriptionRule rule = fromDTO(dto);
        subscriptionManager.updateRule(rule);
        return ResponseEntity.ok(toDTO(rule));
    }
    
    /**
     * Delete rule
     */
    @DeleteMapping("/rules/{ruleId}")
    public ResponseEntity<Void> deleteRule(@PathVariable String ruleId) {
        subscriptionManager.removeRule(ruleId);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Enable/disable rule
     */
    @PatchMapping("/rules/{ruleId}/enabled")
    public ResponseEntity<EventSubscriptionConfigDTO> toggleRule(@PathVariable String ruleId,
                                                              @RequestParam boolean enabled) {
        return subscriptionManager.getRule(ruleId)
                .map(rule -> {
                    // Create updated rule with new enabled status
                    EventSubscriptionRule updatedRule = new EventSubscriptionRule(
                            rule.getRuleId(),
                            rule.getRuleName(),
                            rule.getDescription(),
                            rule.getEventTypePattern(),
                            rule.getSourcePattern(),
                            rule.getFilterCriteria(),
                            rule.getTargetHandlers(),
                            rule.getMode(),
                            enabled,
                            rule.getPriority(),
                            rule.getConfiguration()
                    );
                    subscriptionManager.updateRule(updatedRule);
                    return ResponseEntity.ok(toDTO(updatedRule));
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    // Conversion methods
    private EventSubscriptionConfigDTO toDTO(EventSubscriptionRule rule) {
        EventSubscriptionConfigDTO dto = new EventSubscriptionConfigDTO();
        dto.setRuleId(rule.getRuleId());
        dto.setRuleName(rule.getRuleName());
        dto.setDescription(rule.getDescription());
        dto.setEventTypePattern(rule.getEventTypePattern());
        dto.setSourcePattern(rule.getSourcePattern());
        dto.setFilterCriteria(rule.getFilterCriteria());
        dto.setTargetHandlers(rule.getTargetHandlers());
        dto.setMode(EventSubscriptionConfigDTO.SubscriptionMode.valueOf(rule.getMode().name()));
        dto.setEnabled(rule.isEnabled());
        dto.setPriority(rule.getPriority());
        dto.setConfiguration(rule.getConfiguration());
        return dto;
    }
    
    private EventSubscriptionRule fromDTO(EventSubscriptionConfigDTO dto) {
        return new EventSubscriptionRule(
                dto.getRuleId(),
                dto.getRuleName(),
                dto.getDescription(),
                dto.getEventTypePattern(),
                dto.getSourcePattern(),
                dto.getFilterCriteria(),
                dto.getTargetHandlers(),
                EventSubscriptionRule.SubscriptionMode.valueOf(dto.getMode().name()),
                dto.isEnabled(),
                dto.getPriority(),
                dto.getConfiguration()
        );
    }
}