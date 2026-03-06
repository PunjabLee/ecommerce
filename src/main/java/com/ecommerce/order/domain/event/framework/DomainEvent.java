package com.ecommerce.order.domain.event.framework;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Generic Event Base Class
 * 通用事件基类
 * 
 * Features:
 * - Type-safe event identification
 * - Metadata support
 * - Context information
 * - Extensible payload structure
 */
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public abstract class DomainEvent {
    
    @EqualsAndHashCode.Include
    private final String eventId;
    
    private final String eventType;
    private final String source;
    private final LocalDateTime timestamp;
    private final Map<String, Object> metadata;
    private final String correlationId;
    
    protected DomainEvent(String eventType, String source, Map<String, Object> metadata) {
        this.eventId = generateEventId();
        this.eventType = eventType;
        this.source = source;
        this.timestamp = LocalDateTime.now();
        this.metadata = Collections.unmodifiableMap(new HashMap<>(metadata));
        this.correlationId = (String) metadata.getOrDefault("correlationId", UUID.randomUUID().toString());
    }
    
    protected DomainEvent(String eventType, String source) {
        this(eventType, source, Collections.emptyMap());
    }
    
    /**
     * Get event payload as typed object
     */
    public abstract <T> T getPayload(Class<T> payloadType);
    
    /**
     * Get event payload as map
     */
    public abstract Map<String, Object> getPayloadAsMap();
    
    /**
     * Validate event integrity
     */
    public abstract boolean isValid();
    
    private String generateEventId() {
        return "EVENT_" + UUID.randomUUID().toString().replace("-", "").toUpperCase().substring(0, 16);
    }
    
    /**
     * Builder pattern for event creation
     */
    public static class EventBuilder<T extends DomainEvent> {
        private String eventType;
        private String source;
        private Map<String, Object> metadata = new HashMap<>();
        private Object payload;
        
        public EventBuilder<T> eventType(String eventType) {
            this.eventType = eventType;
            return this;
        }
        
        public EventBuilder<T> source(String source) {
            this.source = source;
            return this;
        }
        
        public EventBuilder<T> metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }
        
        public EventBuilder<T> payload(Object payload) {
            this.payload = payload;
            return this;
        }
        
        @SuppressWarnings("unchecked")
        public T build() {
            // This would be implemented by concrete event builders
            return (T) new GenericEvent(eventType, source, metadata, payload);
        }
    }
}