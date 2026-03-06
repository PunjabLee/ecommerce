# Event-Driven Architecture with Frontend Configuration

## Overview

This implementation provides a highly abstract, configurable event system that can be managed through frontend configuration. The system supports:

- Generic event handling for any business domain
- Frontend-configurable subscription rules
- Hook-based subscription mechanisms
- Real-time preview capabilities
- Template management for reusable configurations

## Architecture Components

### 1. Core Framework (`domain.event.framework`)

**DomainEvent** - Abstract base class for all events
```java
public abstract class DomainEvent {
    protected String eventId;
    protected String eventType;
    protected String source;
    protected LocalDateTime timestamp;
    protected Map<String, Object> metadata;
    // ... methods for payload handling and validation
}
```

**GenericEvent** - Concrete implementation for flexible event types
```java
public class GenericEvent extends DomainEvent {
    private final Object payload;
    // Supports any payload type with type-safe access
}
```

### 2. Subscription Management (`domain.event.subscription`)

**EventSubscriptionRule** - Configurable routing rules
```java
public class EventSubscriptionRule {
    private String eventTypePattern;    // Regex pattern matching
    private String sourcePattern;       // Source filtering
    private Map<String, Object> filterCriteria;  // Metadata filtering
    private List<String> targetHandlers;         // Handler routing
    private SubscriptionMode mode;               // Sync/Async/Fire-and-forget
}
```

**EventSubscriptionManager** - Central routing service
- Manages subscription rules
- Routes events to appropriate handlers
- Supports multiple execution modes

### 3. Handler System (`domain.event.handler`)

**EventHandler<T>** - Generic handler interface
```java
public interface EventHandler<T extends DomainEvent> {
    void handle(T event);
    Class<T> getEventType();
    String getName();
    boolean canHandle(DomainEvent event);
}
```

### 4. Frontend Configuration API (`interfaces.rest`)

**EventConfigController** - REST API for rule management
- CRUD operations for subscription rules
- Enable/disable functionality
- Real-time configuration updates

**EventTemplateController** - Template management
- Create and manage reusable templates
- Apply templates to generate rules
- Public template sharing

**EventPreviewController** - Real-time simulation
- Create preview sessions with sample data
- Simulate event processing
- View results and debugging information

## Frontend Configuration Features

### 1. Drag-and-Drop Rule Builder
- Visual interface for creating subscription rules
- Pattern matching configuration
- Handler selection and ordering
- Real-time validation

### 2. Template Management
- Save configurations as reusable templates
- Share templates across teams
- Parameterized template application
- Version control for templates

### 3. Real-time Preview
- Simulate event processing with sample data
- View matching rules and handlers
- Debug execution flow
- Performance metrics

### 4. Context-aware Recommendations
- Analyze existing event patterns
- Suggest optimal handler configurations
- Recommend template applications
- Performance optimization suggestions

## API Endpoints

### Event Configuration
```
GET    /api/event-config/rules          # Get all rules
POST   /api/event-config/rules          # Create new rule
PUT    /api/event-config/rules/{id}     # Update rule
DELETE /api/event-config/rules/{id}     # Delete rule
PATCH  /api/event-config/rules/{id}/enabled # Toggle rule
```

### Template Management
```
GET    /api/event-templates             # Get all templates
GET    /api/event-templates/public       # Get public templates
POST   /api/event-templates             # Create template
POST   /api/event-templates/{id}/apply  # Apply template
DELETE /api/event-templates/{id}         # Delete template
```

### Real-time Preview
```
POST   /api/event-preview/sessions      # Create preview session
POST   /api/event-preview/sessions/{id}/run # Run preview
GET    /api/event-preview/sessions/{id}  # Get session
DELETE /api/event-preview/sessions/{id}  # Delete session
```

## Usage Examples

### 1. Creating a Subscription Rule via API
```json
{
  "ruleName": "Order Payment Processing",
  "eventTypePattern": "ORDER_.*",
  "sourcePattern": "order-service",
  "filterCriteria": {
    "status": "PAID"
  },
  "targetHandlers": ["paymentEventHandler", "notificationHandler"],
  "mode": "ASYNCHRONOUS",
  "enabled": true,
  "priority": 100
}
```

### 2. Applying a Template
```json
{
  "instanceName": "Customer Order Processing",
  "parameters": {
    "department": "sales",
    "notificationEmail": "sales@company.com"
  }
}
```

### 3. Preview Session
```json
{
  "sessionName": "Order Flow Test",
  "sampleEvents": [
    {
      "eventType": "ORDER_CREATED",
      "source": "order-service",
      "metadata": {"customerId": "CUST_001"},
      "payload": {"orderId": "ORDER_123", "amount": 99.99}
    }
  ]
}
```

## Implementation Benefits

### 1. High Abstraction
- Single interface for all event types
- Type-safe event handling
- Extensible framework design

### 2. Frontend Configurability
- No code changes required for new event types
- Visual rule management
- Real-time configuration updates
- Template-driven approach

### 3. Flexible Subscription
- Pattern-based event matching
- Multiple handler support
- Configurable execution modes
- Priority-based processing

### 4. Business Domain Agnostic
- Works with any business events
- Configurable filtering criteria
- Extensible handler system
- Template reusability

## Integration Points

### 1. With Existing Order System
The new framework can coexist with existing order events:
- Existing `@EventListener` annotations continue to work
- New generic handlers can be added
- Gradual migration path available

### 2. With State Machine
- Event handlers can trigger state transitions
- Configurable state change rules
- Integration with existing state machine service

### 3. With Distributed Locks
- Handlers can use distributed locking
- Configurable concurrency control
- Integration with existing lock service

## Best Practices

### 1. Event Design
- Use descriptive event types
- Include relevant metadata
- Keep payloads lightweight
- Consider event versioning

### 2. Handler Implementation
- Make handlers idempotent
- Handle failures gracefully
- Log important events
- Consider performance implications

### 3. Configuration Management
- Use templates for common patterns
- Enable rules gradually
- Monitor handler performance
- Document configuration decisions

## Future Enhancements

### 1. Advanced Features
- Event streaming support
- Complex event processing
- Machine learning-based recommendations
- Advanced filtering capabilities

### 2. Monitoring & Analytics
- Event processing metrics
- Handler performance dashboards
- Configuration impact analysis
- Automated optimization suggestions

### 3. Integration Capabilities
- External system integration
- Webhook support
- Message queue integration
- API gateway integration

This implementation provides a robust foundation for event-driven architecture with comprehensive frontend configuration capabilities.