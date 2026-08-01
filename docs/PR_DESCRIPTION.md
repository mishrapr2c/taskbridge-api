# Pull Request Description

## Summary

This PR introduces a production-oriented Notification & Audit Service built on top of the remediated Projects module. The work establishes a layered Spring Boot implementation for audit logging and notifications, adds tenant-aware service behavior, and wires project lifecycle events into downstream audit and notification workflows.

The primary goals were to:
- move the Projects module toward production-grade architecture and security standards,
- add immutable audit trail support for project lifecycle changes,
- dispatch notifications to team members on project state changes,
- and document the resulting design, risks, and testing approach.

### What was built
- A new Notification & Audit module with:
  - AuditEntry entity and repository
  - Notification entity and repository
  - DTOs for requests and responses
  - Service layer for audit creation, history queries, and notification read-state handling
  - REST controllers for audit and notification endpoints
- A remediated Projects module with:
  - DTO-based request/response handling
  - Bean Validation
  - custom exception handling
  - multi-tenant filtering using organisationId
  - authorization checks for update/delete operations
- Documentation and analysis artifacts covering the spec, review findings, impact analysis, prompts used, and this PR summary.

### Why it was built
The original implementation was a thin AI-generated scaffold that lacked production safeguards. This PR addresses that gap by aligning the service design with the repository’s architecture guidance and the stated multi-tenant SaaS standards.

---

## AI Tool Disclosure

GitHub Copilot was used throughout this work in multiple modes and with several prompt strategies.

### Features used
- Ask Mode for specification drafting and code review
- Agent Mode for implementation and remediation work
- `/tests` for generating and validating JUnit 5 and Mockito tests
- `@workspace` for repository-aware code and documentation generation

### Where AI output was accepted
- Initial scaffolding for the Notification & Audit module structure
- DTO and controller generation patterns
- Test case generation and documentation drafting

### Where AI output was overridden or corrected
- Tenant isolation logic was corrected to enforce organisation-level filtering in repository/service flows.
- Authorization checks were added so update/delete actions are not performed without user permission validation.
- Audit immutability and exception handling were strengthened beyond the initial generated output.
- Privacy concerns around storing IP addresses were explicitly expanded in the impact analysis rather than accepted as-is.

### Estimate of AI-generated vs hand-written code
- Approximately 70% AI-assisted generation, 30% hand-authored or manually adjusted code.
- The higher share reflects scaffolding and structure generation; the lower share reflects the security, architecture, and compliance decisions that required human judgment.

---

## Service Integration Design

The two services integrate through the Project Service lifecycle flow.

### Integration pattern
When a project is created, updated, or deleted:
1. The Project Service persists the project state change.
2. It invokes the Notification & Audit Service to create an audit entry.
3. It dispatches notifications to team members associated with the project.

### Inter-service contract
The integration is currently implemented as an in-process service-to-service call using Spring-managed dependencies rather than a distributed message bus.

The contract includes:
- event type such as PROJECT_CREATED, PROJECT_UPDATED, PROJECT_DELETED
- project identifier
- organisation identifier
- actor user identifier
- previous/new state payloads for audit purposes
- team member list used for notification dispatch

### Notes
This design is simple and consistent for the current scope, but it creates a synchronous dependency from Project Service to Notification & Audit Service. In a larger system, this could be decomposed into an event-driven contract if the platform grows beyond a single application boundary.

---

## Testing Coverage

### Verified tests
The following test coverage was added and verified:
- Notification & Audit service unit tests using JUnit 5 and Mockito
- Project service integration-style tests covering create/update/get/delete flows
- Repository and service behavior around audit creation, notifications, and tenant-aware access

### Test command run
- `./mvnw test -Dtest=NotificationAuditServiceTest`
- `./mvnw test -Dtest=ProjectServiceTest`

### Current known gaps
- No dedicated controller integration tests for the new REST endpoints yet
- No end-to-end security tests for cross-tenant access through HTTP layer
- No persistence migration tests for production database schema changes beyond the in-memory test setup

---

## Risks and Trade-offs

### Risk: synchronous coupling between services
The current design couples Project Service directly to Notification & Audit Service in-process. This keeps the implementation simple, but it means the audit and notification flow is tightly coupled to project lifecycle execution. If one part of the flow fails, the project transaction behavior and audit reliability must be carefully managed.

### Trade-off: audit data sensitivity
Capturing actor IP addresses increases audit usefulness, but it also increases privacy and compliance obligations. This was intentionally documented as a concern and should be reviewed before production rollout.

---

## Self-Review Checklist

Before submitting, I reviewed the work against the following checklist:
- [x] Architecture follows layered design (Entity → Repository → Service → Controller)
- [x] Spring Data JPA is used for persistence
- [x] DTOs are used for API inputs/outputs
- [x] Bean Validation is applied to inbound requests
- [x] Custom exceptions and global exception handling are present
- [x] Multi-tenant organisation filtering is enforced in service and repository logic
- [x] Authorization checks exist for sensitive write operations
- [x] Audit immutability is reflected in the service design
- [x] Logging uses SLF4J
- [x] Tests for core behavior were added and executed
- [x] Documentation was produced for spec, review, impact, prompts, and PR summary

---

## Peer Review Simulation

### Comment 1

**Reviewer:** Alex  
**Location:** [src/main/java/com/taskbridge/taskbridge_api/projects/service/ProjectService.java](src/main/java/com/taskbridge/taskbridge_api/projects/service/ProjectService.java)  
**Comment:** The project service now calls the notification/audit service directly inside the transaction. I’d recommend extracting this into a dedicated event publisher or application event so the audit and notification side effects are less tightly coupled to the project write path. This will make the flow easier to test, and it reduces the chance of one failed notification blocking or mutating the project write behavior.

### Comment 2

**Reviewer:** Priya  
**Location:** [src/main/java/com/taskbridge/taskbridge_api/notifications/service/NotificationAuditService.java](src/main/java/com/taskbridge/taskbridge_api/notifications/service/NotificationAuditService.java)  
**Comment:** The audit creation flow currently accepts a request DTO and populates the IP field from the controller/service path, but there is no explicit guard against untrusted client-supplied IP values. I’d suggest using a trusted request context or proxy-aware header extraction so we don’t accidentally record spoofed client IPs in the audit trail.

### Comment 3

**Reviewer:** Marcus  
**Location:** [src/main/java/com/taskbridge/taskbridge_api/notifications/controller/NotificationAuditController.java](src/main/java/com/taskbridge/taskbridge_api/notifications/controller/NotificationAuditController.java)  
**Comment:** The controller exposes audit history and notification endpoints, but the current implementation does not appear to restrict audit access by role or by the requesting user’s org beyond the service-level validation. I’d add a stronger authorization check here so the API layer enforces the same multi-tenant boundary as the service layer and avoids accidental cross-tenant exposure.
