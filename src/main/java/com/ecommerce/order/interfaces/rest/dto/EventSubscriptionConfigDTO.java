package com.ecommerce.order.interfaces.rest.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Event Subscription Configuration DTO
 * 事件订阅配置数据传输对象
 */
@Data
public class EventSubscriptionConfigDTO {
    private String ruleId;
    private String ruleName;
    private String description;
    private String eventTypePattern;
    private String sourcePattern;
    private Map<String, Object> filterCriteria;
    private List<String> targetHandlers;
    private SubscriptionMode mode;
    private boolean enabled;
    private int priority;
    private Map<String, Object> configuration;
    
    public enum SubscriptionMode {
        SYNCHRONOUS,
        ASYNCHRONOUS,
        FIRE_AND_FORGET
    }
}