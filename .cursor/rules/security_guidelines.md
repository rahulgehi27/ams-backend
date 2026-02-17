## Core Security Principles

### 1. Input Validation & Sanitization
- Validate user input at API boundaries using FluentValidation or similar libraries
- Treat all inbound data as untrusted (route params, query params, custom headers, etc.)
- Enforce maximum length constraints on string inputs
- Validate data types, formats, and ranges before processing
- Reject invalid input early with appropriate HTTP 400 responses
- Avoid trusting client-provided data, even if authenticated
- Consider enforcing size limits on request payloads and file uploads

### 2. SQL Injection Prevention
- Use parameterized queries exclusively (Entity Framework, Dapper)
- Avoid concatenating user input into SQL strings
- Prefer stored procedures with parameters over dynamic SQL
- When using SqlDataClient, use parameter collections
- Whitelist any dynamic ORDER BY or SORT fields (validate against allowed columns)

### 3. Authentication & Authorization
- Apply `[Authorize]` attribute to controllers except explicitly public endpoints
- Every endpoint should require authentication unless explicitly documented as public
- Use policy-based authorization for complex business rules
- Verify user claims and roles in business logic when necessary
- Avoid bypassing authentication checks in development code
- Retrieve UserId from authenticated context, not from request body
- Enforce access control server-side - do not rely on client/UI

### 4. Sensitive Data Protection
- Avoid logging passwords, tokens, API keys, or PII in plain text
- Use `[FromHeader]` for authentication tokens rather than query strings
- Avoid placing sensitive data in URLs (route/query) - URLs are frequently logged
- Minimize PII in API responses; consider redacting/masking in logs
- Sanitize exception messages before returning to client
- Consider using SecureString or similar for in-memory sensitive data when applicable

### 5. Exception Handling & Information Disclosure
- Catch specific exceptions rather than generic catch-all handlers
- Return generic error messages to clients (avoid stack traces)
- Use centralized exception handling
- Avoid returning stack traces or exception messages to end users
- Use custom error responses that don't expose implementation details
- Avoid returning database error messages to API consumers

### 6. Dependency Injection & Configuration
- Store secrets in Azure Key Vault, User Secrets, or environment variables
- Register services with appropriate lifetimes (Scoped for DB contexts)
- Avoid instantiating repositories or managers with `new` keyword

### 7. Logging & Auditing
- Log authentication failures and authorization denials
- Log business-critical operations (CRUD on sensitive entities)
- Use structured logging with semantic properties, not string interpolation
- Avoid logging full request/response payloads containing PII
- Never log secrets, tokens, or credentials
