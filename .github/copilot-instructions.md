# GitHub Copilot Project Instructions

## Project Overview

TaskBridge is a multi-tenant B2B SaaS platform that enables engineering teams to manage projects and milestones. This codebase contains multiple services including Project Service and Notification & Audit Service.

All generated code must follow the standards defined below.


## Technology Stack

- Java 17
- Spring Boot 3.5
- Spring Data JPA
- Hibernate
- MySQL
- Spring Security
- Maven
- Lombok
- SLF4J with Logback
- JUnit 5
- Mockito


## Architecture Standards

Follow strict layered architecture:

Controller
→ Service
→ Repository
→ Entity

Rules:

- Controllers should validate requests and handle HTTP request/response concerns only.
- Controllers must never access repositories directly.
- Services contain business logic.
- Services must never contain SQL statements.
- Prefer DTOs over exposing entities through APIs.
- Business rules must reside in service classes.
- Repositories handle persistence using Spring Data JPA.
- Entities represent database tables.


## Multi-Service Design Rules

This project contains multiple services:

### Project Service
Responsible for:
- Project creation
- Project retrieval
- Project milestone updates
- Project ownership and team management

### Notification & Audit Service
Responsible for:
- Audit event recording
- Audit history retrieval
- Notification generation
- Notification status tracking

Services communicate through well-defined interfaces and DTOs.

Avoid tight coupling between services.


## Multi-Tenant Security Rules

TaskBridge is a multi-tenant SaaS platform.

Every entity must contain:

- organisationId

Every query must enforce:

- organisation-level filtering

Rules:

- Users must only access resources belonging to their organisation.
- Never return data outside the requester's organisation.
- Authorization checks must be performed in service layer.
- Reject cross-tenant access attempts.


## Authentication & Authorization

- Use Spring Security.
- Assume requests contain authenticated user identity.
- Validate ownership before data access.
- Validate user permissions before updates or deletes.
- Admin-only operations must be explicitly enforced.


## Data Protection

Never expose:

- Internal exception details
- Stack traces
- Database errors
- Sensitive user information

Use DTOs for all API responses.


## Coding Standards

- Classes: PascalCase
- Methods: camelCase
- Variables: camelCase
- Constants: UPPER_SNAKE_CASE

Additional Rules:

- Use constructor injection.
- Follow SOLID principles.
- Keep meaningful class, method and variable names.
- Keep methods focused and small.
- Add JavaDoc to all public methods.
- Avoid duplicate logic.
- Prefer composition over duplication.


## Validation Standards

Use Bean Validation.

Examples:

- @NotBlank
- @NotNull
- @Positive
- @Size
- @Valid

Validate all inbound request DTOs.


## Logging Standards

Use SLF4J.

Log:

- Business events
- Security violations
- Audit events
- Errors

Never log:

- Credentials
- Tokens
- Sensitive user data


## Audit Requirements

Audit records are immutable.

Rules:

- No updates allowed
- No delete operations allowed
- Every audit record must capture:
  - Event type
  - Entity type
  - Entity ID
  - Actor user ID
  - Organisation ID
  - Previous state
  - New state
  - Timestamp


## Error Handling

Use custom exceptions:

- ResourceNotFoundException
- ValidationException
- UnauthorizedAccessException
- BusinessRuleException

Use a global exception handler for consistent API responses.


## Testing Standards

Minimum coverage: 80%

Required:

- Unit Tests
- Integration Tests
- Validation Tests
- Authorization Tests
- Service Tests

Every feature must include:

- Happy path tests
- Negative tests
- Edge-case tests


## GitHub Copilot Guidance

Before generating code:

- Follow layered architecture.
- Follow multi-tenant isolation rules.
- Generate DTOs where appropriate.
- Use repository pattern.
- Add validation.
- Add logging.
- Add exception handling.
- Prefer secure implementations.
- Consider auditability and maintainability.

If a requirement is unclear, choose the safest implementation.