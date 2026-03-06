package com.ecommerce.order.interfaces.rest.dto;

import lombok.Data;

/**
 * Event Handler Info DTO
 * 事件处理器信息DTO
 */
@Data
public class EventHandlerInfoDTO {
    private String name;
    private String eventType;
    private boolean enabled;
    private int timeoutSeconds;
    private String description;
}