# Architecture Guide for Enterprise Java Web Applications

## Table of Contents
1. [Clean Architecture Principles](#clean-architecture-principles)
2. [Layer Responsibilities](#layer-responsibilities)
3. [Dependency Management](#dependency-management)
4. [API Design Principles](#api-design-principles)

---

## Clean Architecture Principles

This solution follows Clean Architecture with clear separation of concerns:

- **Dependencies flow inward**: Outer layers depend on inner layers, never the reverse
- **Inner layers are agnostic**: Core business logic has no knowledge of infrastructure
- **Interfaces define contracts**: Each layer exposes interfaces for loose coupling
- **Models are layer-specific**: Each layer has its own model definitions to prevent coupling
- **Testability**: Business logic can be tested independently of infrastructure

---

## Layer Responsibilities

### API Layer

**Purpose**: HTTP interface for the application

**Responsibilities**:
- Expose HTTP endpoints and route requests to appropriate handlers
- Handle HTTP-specific concerns such as status codes, headers, and authentication
- Transform API-specific models to/from business layer models
- Perform initial input validation (structure, format, required fields)

**Key Characteristics**:
- Controllers remain thin with no business logic embedded
- All business logic is delegated to the service/manager layer
- Uses dependency injection to maintain loose coupling with other layers
- Focuses solely on HTTP request/response handling

### Business Logic Layer

**Purpose**: Core business rules and orchestration

**Responsibilities**:
- Implement and enforce all business rules and workflows
- Orchestrate operations across repositories and external services
- Manage transactional boundaries and business-level error handling
- Validate business rules beyond basic input validation
- Coordinate data transformations between different layer models

**Key Characteristics**:
- Contains all business logic and domain rules
- Remains technology-agnostic with no dependencies on databases, HTTP frameworks, or infrastructure concerns
- Orchestrates interactions between data access and external services
- Maps between business models and infrastructure models

### Data Access Layer (Repository Pattern)

**Purpose**: Data persistence abstraction

**Responsibilities**:

#### Read Repository:
- Handle all query operations without any data modifications
- Optimize for read performance (e.g., read-only connections, caching)
- Return data models appropriate for the application layer

#### Write Repository:
- Manage Create, Update, and Delete operations
- Handle transaction management and ensure data consistency
- Persist changes to the underlying data store

**Key Characteristics**:
- Abstracts the underlying data access technology (ORM, micro-ORM, or direct database access)
- Implements the repository pattern to provide a consistent interface
- Separates read and write interfaces following CQRS pattern for scalability
- Isolates data access logic from business logic

### External Services Layer

**Purpose**: Integration with external systems and third-party services

**Responsibilities**:
- Communicate with external APIs and services
- Implement resilience patterns such as retry logic and circuit breakers
- Transform external data formats to internal domain models
- Handle service-specific error scenarios and timeouts

**Key Characteristics**:
- Uses HTTP clients with proper lifetime management (e.g., factory patterns, singleton patterns)
- Implements resilience policies to handle transient failures
- Logs all external service interactions for monitoring and troubleshooting
- Provides abstractions over external service contracts

### Validation Layer

**Purpose**: Input and business rule validation

**Responsibilities**:
- Validate API model inputs for structure, format, and constraints
- Enforce data integrity rules before processing
- Provide descriptive and actionable validation messages
- Separate validation concerns from business logic

**Key Characteristics**:
- Uses validation frameworks or libraries to define rules declaratively
- Validates input before passing to business logic layer
- Returns consistent validation error formats
- Can be composed of multiple validation strategies

### Mapping Layer

**Purpose**: Object-to-object transformations between layer boundaries

**Responsibilities**:
- Define clear mappings between models from different layers
- Support bi-directional transformations where appropriate
- Handle complex property mappings and transformations
- Keep mapping logic centralized and maintainable

**Key Characteristics**:
- Uses mapping libraries or manual mapping depending on complexity
- Organizes mapping profiles by layer boundary (API↔Business, Business↔Data)
- Ensures type safety and compile-time checking where possible
- Handles null values and default mappings appropriately

---

## Dependency Management

### Dependency Injection Registration

**Organization Strategy**:
Organize service registrations logically by layer and concern:

- **Data Access Layer**: Register repository implementations with appropriate lifetimes
- **Business Logic Layer**: Register service and manager implementations
- **External Services**: Register HTTP clients with resilience policies and proper configuration
- **Cross-Cutting Concerns**: Register utilities, mappers, and shared services

### Service Lifetimes

Choosing the correct service lifetime is critical for performance and correctness:

| Lifetime | When to Use | Considerations |
|----------|-------------|----------------|
| **Transient** | Created each time requested | Use for lightweight, stateless services with no shared state |
| **Scoped** | Created once per request | Ideal for repositories, business services, and database contexts |
| **Singleton** | Created once for application lifetime | Use for stateless utilities, configuration, and caches |

**Critical Rule**: Never inject scoped services into singleton services, as this creates memory leaks and incorrect behavior.

### Resilience Patterns

**For External Service Calls**:
Implement resilience patterns to handle transient failures and prevent cascading failures:

- **Retry Policies**: Automatically retry failed requests with exponential backoff
- **Circuit Breaker**: Stop calling failing services temporarily to allow recovery
- **Timeout Policies**: Prevent indefinite waits for unresponsive services
- **Fallback Strategies**: Provide alternative responses when services are unavailable

**Implementation Approaches**:
- Use resilience libraries to define and compose policies
- Configure retry counts, delay durations, and circuit breaker thresholds
- Log all resilience events for monitoring and alerting
- Test resilience behavior under failure conditions

---

## API Design Principles

### RESTful Conventions

**Resource-Based Design**:
- Design endpoints around resources (nouns) rather than actions (verbs)
- Use standard HTTP methods to indicate operations on resources
- Structure URLs hierarchically to represent resource relationships
- Maintain consistency across all endpoints

**Endpoint Structure**:
- Base URL pattern: `api/{version}/{resource}`
- Child resources: `api/{version}/{parent}/{id}/{child}`
- Avoid including verbs in URLs (the HTTP method conveys the action)

### HTTP Method Conventions

| Method | Purpose | Idempotent | Safe | Typical Response |
|--------|---------|------------|------|------------------|
| **GET** | Retrieve resources | Yes | Yes | 200 OK, 404 Not Found |
| **POST** | Create new resources | No | No | 201 Created, 400 Bad Request |
| **PUT** | Update/replace entire resource | Yes | No | 204 No Content, 404 Not Found |
| **PATCH** | Partially update resource | No | No | 204 No Content, 404 Not Found |
| **DELETE** | Remove resources | Yes | No | 204 No Content, 404 Not Found |

**Idempotency**: Making the same request multiple times produces the same result

**Safety**: Request does not modify state on the server

### Route Naming Best Practices

**Correct Approach** (Resource-based with nouns):
- `/api/users`
- `/api/users/{userId}`
- `/api/users/{userId}/orders`
- `/api/orders/{orderId}/items`

**Incorrect Approach** (Action-based with verbs):
- `/api/GetUsers`
- `/api/CreateUser`
- `/api/UpdateUserProfile`
- `/api/DeleteUser`

### HTTP Status Codes

**Success Codes**:
- **200 OK**: Successful GET request returning data
- **201 Created**: Successful POST request creating a new resource
- **204 No Content**: Successful PUT/DELETE with no response body

**Client Error Codes**:
- **400 Bad Request**: Request validation failed or malformed input
- **401 Unauthorized**: Authentication required or failed
- **403 Forbidden**: Authenticated but lacks necessary permissions
- **404 Not Found**: Requested resource does not exist
- **409 Conflict**: Business rule violation or resource state conflict

**Server Error Codes**:
- **500 Internal Server Error**: Unhandled exception (should be caught by global error handler)
- **503 Service Unavailable**: Service temporarily unavailable or overloaded

**Best Practice**: Use global exception handlers to ensure consistent error response formats and prevent leaking implementation details.
