package com.ecommerce.order.interfaces.rest;

import com.ecommerce.order.domain.event.framework.DomainEvent;
import com.ecommerce.order.domain.event.framework.GenericEvent;
import com.ecommerce.order.domain.event.preview.EventPreviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Event Preview Controller
 * 事件预览控制器
 */
@RestController
@RequestMapping("/api/event-preview")
public class EventPreviewController {
    
    @Autowired
    private EventPreviewService previewService;
    
    /**
     * Create preview session
     */
    @PostMapping("/sessions")
    public ResponseEntity<EventPreviewService.PreviewSession> createSession(@RequestBody CreateSessionRequest request) {
        List<DomainEvent> sampleEvents = request.getSampleEvents().stream()
                .map(this::createEventFromMap)
                .collect(java.util.stream.Collectors.toList());
        
        EventPreviewService.PreviewSession session = 
                previewService.createPreviewSession(request.getSessionName(), sampleEvents);
        return ResponseEntity.ok(session);
    }
    
    /**
     * Run preview
     */
    @PostMapping("/sessions/{sessionId}/run")
    public ResponseEntity<?> runPreview(@PathVariable String sessionId) {
        try {
            CompletableFuture<EventPreviewService.PreviewResult> future = previewService.runPreview(sessionId);
            EventPreviewService.PreviewResult result = future.get(); // Blocking for simplicity
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    
    /**
     * Get preview session
     */
    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<EventPreviewService.PreviewSession> getSession(@PathVariable String sessionId) {
        EventPreviewService.PreviewSession session = previewService.getPreviewSession(sessionId);
        if (session == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(session);
    }
    
    /**
     * Delete preview session
     */
    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<Void> deleteSession(@PathVariable String sessionId) {
        previewService.deletePreviewSession(sessionId);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Create event from map data
     */
    @SuppressWarnings("unchecked")
    private DomainEvent createEventFromMap(Map<String, Object> eventMap) {
        String eventType = (String) eventMap.get("eventType");
        String source = (String) eventMap.get("source");
        Map<String, Object> metadata = (Map<String, Object>) eventMap.getOrDefault("metadata", new HashMap<>());
        Object payload = eventMap.get("payload");
        
        return new GenericEvent(eventType, source, metadata, payload);
    }
    
    /**
     * Create session request DTO
     */
    public static class CreateSessionRequest {
        private String sessionName;
        private List<Map<String, Object>> sampleEvents;
        
        // Getters and setters
        public String getSessionName() { return sessionName; }
        public void setSessionName(String sessionName) { this.sessionName = sessionName; }
        public List<Map<String, Object>> getSampleEvents() { return sampleEvents; }
        public void setSampleEvents(List<Map<String, Object>> sampleEvents) { this.sampleEvents = sampleEvents; }
    }
}