package com.ecommerce.order.domain.event.preview;

import com.ecommerce.order.domain.event.framework.DomainEvent;
import com.ecommerce.order.domain.event.framework.GenericEvent;
import com.ecommerce.order.domain.event.subscription.EventSubscriptionManager;
import com.ecommerce.order.domain.event.subscription.EventSubscriptionRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Event Preview Service
 * 事件预览服务
 * 
 * Provides real-time simulation of event processing
 */
@Service
public class EventPreviewService {
    
    @Autowired
    private EventSubscriptionManager subscriptionManager;
    
    private final Map<String, PreviewSession> previewSessions = new ConcurrentHashMap<>();
    
    /**
     * Create preview session
     */
    public PreviewSession createPreviewSession(String sessionName, List<DomainEvent> sampleEvents) {
        String sessionId = UUID.randomUUID().toString();
        PreviewSession session = new PreviewSession(sessionId, sessionName, sampleEvents);
        previewSessions.put(sessionId, session);
        return session;
    }
    
    /**
     * Run preview simulation
     */
    public CompletableFuture<PreviewResult> runPreview(String sessionId) {
        PreviewSession session = previewSessions.get(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Preview session not found: " + sessionId);
        }
        
        return CompletableFuture.supplyAsync(() -> {
            List<PreviewResult.EventProcessingResult> results = new ArrayList<>();
            
            for (DomainEvent event : session.getSampleEvents()) {
                PreviewResult.EventProcessingResult result = processEventPreview(event);
                results.add(result);
            }
            
            return new PreviewResult(sessionId, session.getSessionName(), results);
        });
    }
    
    /**
     * Process single event preview
     */
    private PreviewResult.EventProcessingResult processEventPreview(DomainEvent event) {
        List<EventSubscriptionRule> matchingRules = new ArrayList<>();
        List<String> matchedHandlers = new ArrayList<>();
        List<String> executedHandlers = new ArrayList<>();
        List<String> failedHandlers = new ArrayList<>();
        
        // Find matching rules
        for (EventSubscriptionRule rule : subscriptionManager.getAllRules()) {
            EventSubscriptionRule.EventContext context = 
                new EventSubscriptionRule.EventContext(
                    event.getEventType(), 
                    event.getSource(), 
                    event.getMetadata(), 
                    event
                );
            
            if (rule.matches(context)) {
                matchingRules.add(rule);
                matchedHandlers.addAll(rule.getTargetHandlers());
            }
        }
        
        // Simulate handler execution
        for (String handler : matchedHandlers) {
            try {
                // Simulate handler execution (in real implementation, this would call actual handlers)
                simulateHandlerExecution(handler, event);
                executedHandlers.add(handler);
            } catch (Exception e) {
                failedHandlers.add(handler + ": " + e.getMessage());
            }
        }
        
        return new PreviewResult.EventProcessingResult(
                event.getEventId(),
                event.getEventType(),
                matchingRules.size(),
                matchedHandlers,
                executedHandlers,
                failedHandlers
        );
    }
    
    /**
     * Simulate handler execution
     */
    private void simulateHandlerExecution(String handlerName, DomainEvent event) {
        // In a real implementation, this would actually call the handler
        // For preview purposes, we just simulate the execution
        try {
            Thread.sleep(10); // Simulate processing time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Handler execution interrupted", e);
        }
    }
    
    /**
     * Get preview session
     */
    public PreviewSession getPreviewSession(String sessionId) {
        return previewSessions.get(sessionId);
    }
    
    /**
     * Delete preview session
     */
    public void deletePreviewSession(String sessionId) {
        previewSessions.remove(sessionId);
    }
    
    /**
     * Preview Session
     */
    public static class PreviewSession {
        private final String sessionId;
        private final String sessionName;
        private final List<DomainEvent> sampleEvents;
        private final long createdAt;
        
        public PreviewSession(String sessionId, String sessionName, List<DomainEvent> sampleEvents) {
            this.sessionId = sessionId;
            this.sessionName = sessionName;
            this.sampleEvents = new ArrayList<>(sampleEvents);
            this.createdAt = System.currentTimeMillis();
        }
        
        // Getters
        public String getSessionId() { return sessionId; }
        public String getSessionName() { return sessionName; }
        public List<DomainEvent> getSampleEvents() { return sampleEvents; }
        public long getCreatedAt() { return createdAt; }
    }
    
    /**
     * Preview Result
     */
    public static class PreviewResult {
        private final String sessionId;
        private final String sessionName;
        private final List<EventProcessingResult> eventResults;
        private final long completedAt;
        
        public PreviewResult(String sessionId, String sessionName, List<EventProcessingResult> eventResults) {
            this.sessionId = sessionId;
            this.sessionName = sessionName;
            this.eventResults = eventResults;
            this.completedAt = System.currentTimeMillis();
        }
        
        /**
         * Event Processing Result
         */
        public static class EventProcessingResult {
            private final String eventId;
            private final String eventType;
            private final int matchingRuleCount;
            private final List<String> matchedHandlers;
            private final List<String> executedHandlers;
            private final List<String> failedHandlers;
            
            public EventProcessingResult(String eventId, String eventType, int matchingRuleCount,
                                       List<String> matchedHandlers, List<String> executedHandlers,
                                       List<String> failedHandlers) {
                this.eventId = eventId;
                this.eventType = eventType;
                this.matchingRuleCount = matchingRuleCount;
                this.matchedHandlers = matchedHandlers;
                this.executedHandlers = executedHandlers;
                this.failedHandlers = failedHandlers;
            }
            
            // Getters
            public String getEventId() { return eventId; }
            public String getEventType() { return eventType; }
            public int getMatchingRuleCount() { return matchingRuleCount; }
            public List<String> getMatchedHandlers() { return matchedHandlers; }
            public List<String> getExecutedHandlers() { return executedHandlers; }
            public List<String> getFailedHandlers() { return failedHandlers; }
        }
        
        // Getters
        public String getSessionId() { return sessionId; }
        public String getSessionName() { return sessionName; }
        public List<EventProcessingResult> getEventResults() { return eventResults; }
        public long getCompletedAt() { return completedAt; }
    }
}