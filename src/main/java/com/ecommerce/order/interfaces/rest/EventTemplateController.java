package com.ecommerce.order.interfaces.rest;

import com.ecommerce.order.domain.event.subscription.EventSubscriptionRule;
import com.ecommerce.order.domain.event.template.EventSubscriptionTemplate;
import com.ecommerce.order.domain.event.template.EventTemplateManager;
import com.ecommerce.order.interfaces.rest.dto.EventSubscriptionConfigDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Event Template Controller
 * 事件模板控制器
 */
@RestController
@RequestMapping("/api/event-templates")
public class EventTemplateController {
    
    @Autowired
    private EventTemplateManager templateManager;
    
    /**
     * Get all templates
     */
    @GetMapping
    public ResponseEntity<List<EventSubscriptionTemplate>> getAllTemplates() {
        List<EventSubscriptionTemplate> templates = templateManager.getAllTemplates();
        return ResponseEntity.ok(templates);
    }
    
    /**
     * Get public templates
     */
    @GetMapping("/public")
    public ResponseEntity<List<EventSubscriptionTemplate>> getPublicTemplates() {
        List<EventSubscriptionTemplate> templates = templateManager.getPublicTemplates();
        return ResponseEntity.ok(templates);
    }
    
    /**
     * Get template by ID
     */
    @GetMapping("/{templateId}")
    public ResponseEntity<EventSubscriptionTemplate> getTemplate(@PathVariable String templateId) {
        EventSubscriptionTemplate template = templateManager.getTemplate(templateId);
        if (template == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(template);
    }
    
    /**
     * Create new template
     */
    @PostMapping
    public ResponseEntity<EventSubscriptionTemplate> createTemplate(@RequestBody EventSubscriptionTemplate template) {
        templateManager.createTemplate(template);
        return ResponseEntity.ok(template);
    }
    
    /**
     * Apply template to create subscription rule
     */
    @PostMapping("/{templateId}/apply")
    public ResponseEntity<EventSubscriptionConfigDTO> applyTemplate(
            @PathVariable String templateId,
            @RequestBody Map<String, Object> request) {
        
        String instanceName = (String) request.get("instanceName");
        @SuppressWarnings("unchecked")
        Map<String, Object> parameters = (Map<String, Object>) request.get("parameters");
        
        try {
            EventSubscriptionRule rule = templateManager.applyTemplate(templateId, instanceName, parameters);
            EventSubscriptionConfigDTO dto = convertToDTO(rule);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Delete template
     */
    @DeleteMapping("/{templateId}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable String templateId) {
        templateManager.deleteTemplate(templateId);
        return ResponseEntity.noContent().build();
    }
    
    private EventSubscriptionConfigDTO convertToDTO(EventSubscriptionRule rule) {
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
}