package com.ecommerce.order.domain.event.framework;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Generic Event Implementation
 * 通用事件实现
 */
public class GenericEvent extends DomainEvent {
    
    private final Object payload;
    private final Map<String, Object> payloadMap;
    
    public GenericEvent(String eventType, String source, Map<String, Object> metadata, Object payload) {
        super(eventType, source, metadata);
        this.payload = payload;
        this.payloadMap = payload != null ? 
            Collections.unmodifiableMap(convertToMap(payload)) : 
            Collections.emptyMap();
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public <T> T getPayload(Class<T> payloadType) {
        if (payload == null) {
            return null;
        }
        if (payloadType.isInstance(payload)) {
            return (T) payload;
        }
        throw new IllegalArgumentException("Payload is not of type " + payloadType.getName());
    }
    
    @Override
    public Map<String, Object> getPayloadAsMap() {
        return payloadMap;
    }
    
    @Override
    public boolean isValid() {
        return getEventType() != null && !getEventType().isEmpty() && 
               getSource() != null && !getSource().isEmpty();
    }
    
    @SuppressWarnings("unchecked")
    private Map<String, Object> convertToMap(Object obj) {
        if (obj instanceof Map) {
            return (Map<String, Object>) obj;
        }
        // For simple objects, we could use reflection or JSON conversion
        // This is a simplified implementation
        Map<String, Object> map = new HashMap<>();
        map.put("data", obj);
        return map;
    }
}