# SPEC.md

# Technical Specification
## Notification & Audit Service

**Project:** TaskBridge API
**Version:** 1.0
**Author:** Prateek Mishra

# 1. Overview

The Notification & Audit Service extends the existing Project Service by providing ceneralized audit logging and real-time notification capabilities whenever a project milestone ichanges.

This service integrates with the Project Service and records all significant project state changes while notifying relevant team members of those changes.

# 2. Functional Requirements

The service shall:

- Record every project milestone event.
- Audit logging for project milestone events.
- Notification generation for project team members.
- Immutable audit history storage.
- Audit history retrieval with filtering capabilities.
- Multi-tenant access control and data isolation.
- Allow users to retrieve unread notifications.
- Allow users to mark notifications as read.

# 3. Supported Project Events

The initial implementation supports the following milestones events:

- PROJECT_CREATED
- PROJECT_UPDATED
- PROJECT_STATUS_UPDATED
- PROJECT_DELETED
- MILESTONE_CREATED
- MILESTONE_UPDATED
- MILESTONE_CLOSED

# 4. Data Models

## 4.1 AuditEntity

- Fields: 
id                : Long
eventType         : String
entityType        : String
entityId          : Long
actorUserId       : String
organisationId    : String
previousState     : JSON/String
newState          : JSON/String
createdAt         : LocalDateTime

### Constraints

- Audit records are immutable.
- Update operations are prohibited.
- Delete operations are prohibited.
- Audit records must be associated with a valid organisationId.
- Timestamps must be generated automatically by server.

## 4.2 Notification

- Fields:
id                : Long
recipientUserId   : String
organisationId    : String
eventType         : String
projectId         : Long
message           : String
isRead            : Boolean
createdAt         : LocalDateTime

### Constraints

- Notifications can only be marked as read.
- Notification can not be modified after creation except the read status.
- A notification belongs to single recipient user.

# 5. API Contracts

## 5.1 Record Audit Event

**Endpoint:** POST /audit

### Request

```json
{
  "eventType": "PROJECT_STATUS_UPDATED",
  "entityType": "PROJECT",
  "entityId": 1001,
  "actorUserId": "user123",
  "organisationId": "org001",
  "previousState": {
    "status": "IN_PROGRESS"
  },
  "newState": {
    "status": "COMPLETED"
  }
}
```

### Response
```json
{
  "auditId": 501,
  "status": "RECORDED"
}
```

## 5.2 Retrieve Audit History

**Endpoint:** GET /audit/{projectId}

### Query Parameters

- from
- to
- eventType

### Response
```json
[
  {
    "eventType": "PROJECT_STATUS_UPDATED",
    "actorUserId": "user123",
    "timestamp": "2026-07-10T14:00:00"
  }
]
```

## 5.3 Get Unread Notifications

**Endpoint:** GET /notifications/{userId}

### Response
```json
[
  {
    "id": 1,
    "projectId": 1001,
    "message": "Project milestone updated",
    "read": false
  }
]
```

## 5.3 Mark Notification as Read

**Endpoint:** PATCH /notifications/{id}/read

### Response
```json
{
    "message": "Notification marked as read",
}
```

# 6. Integration with Project Service

The Notification & Audit Service integrates directly with the Project Service.
Trigger Events
The Project Service invokes the Notification & Audit Service when:

- A project is created
- A project is updated
- A milestone status changes
- A project is deleted

## 6.1 Integration Flow

Client Request
      ↓
Project Controller
      ↓
Project Service
      ↓
Notification & Audit Service
      ↓
Audit Repository
Notification Repository

## 6.2 Processing flow:

- Project Service receives a project update.
- Existing project state is captured.
- Project update is performed.
- Audit entry is created using previous and new state.
- Notifications are created for project team members.
- Audit and notification records are persisted.

# 7. Validation Rules

## 7.1 Audit Entry Validation

- eventType must be supported.
- entityId must be positive.
- organisationId must not be blank.
- actorUserId must not be blank.

## 7.2 Notification Validation

- recipientUserId must not be blank.
- projectId must be positive.
- message must not be empty.

# 8. Security Constraints

- Multi-tenant access control must be enforced.
- Users can only access audit and notification records associated with their organisation.
- All API endpoints must require authentication and authorization.
- Structured exception handling must be implemented for invalid requests.
- No sensitive information should be logged in audit or notification records.
- Users cannot query audit records from another organisation.
- Users cannot access notifications belonging to other users.
- All service-layer queries must be organisation-filtered.

# 9. Logging Conventions

The service must log:

- Audit creation events
- Notification generation events
- Authorization failures
- Validation failures
- System exceptions

# 10. Copilot Assistance & Human Review

## 10.1 Areas Where Copilot Assisted

Copilot was used to : 

- Drafting the initial version of the technical specification
- Suggesting API endpoints and request/response formats
- Generating data model structures and constraints
- Suggesting validation rules and security constraints

## 10.2 Areas Where Human Review Was Required

The AI generated content was reviewed and refined to ensure:

- Accuracy of functional requirements
- Completeness of supported project events
- Correctness of data models and constraints
- Appropriateness of API contracts and response formats
- Enforcing Audit immutability and notification read-only constraints
- Service boundaries between Project Service and Notification & Audit Service