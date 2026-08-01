# Prompt Chain for Notification & Audit Service Development

## Overview

GitHub Copilot was used throughout the development of the Notification & Audit Service and related documentation. The prompts below were executed in sequence to move from requirements analysis to implementation, testing, impact analysis, and documentation.

---

## Prompt 1 – Generate Technical Specification

### Copilot Feature

Ask Mode + `@workspace`

### Prompt

@workspace

Generate SPEC.md for the Notification & Audit Service based on the project requirements and .github/copilot-instructions.md.

Include:
- Service purpose and responsibilities
- Data models (AuditEntry and Notification) with field types
- API contracts with request/response examples
- Integration points with the Project Service
- Validation rules
- Authorization and multi-tenant security requirements
- Audit immutability requirements
- Logging and compliance considerations
- A section explaining where Copilot assisted and where human review/judgment was applied

Generate the document in markdown format suitable for SPEC.md.

### Prompting Technique

- Specificity
- Constraint-Based Prompting

### Rationale

This prompt converted the business requirements into a technical specification before implementation. It helped define the architecture, data models, security requirements, and integration points.

---

## Prompt 2 – Review Existing Project Service

### Copilot Feature

Ask Mode + `@workspace`

### Prompt

@workspace

Generate REVIEW.md after analysing and reviewing the entire projects module.

Review the code against:
- .github/copilot-instructions.md
- Multi-tenant SaaS security requirements
- Layered architecture principles
- Spring Boot best practices
- Validation and error handling standards

Identify issues related to:
- Architecture
- Security
- Authorization
- Tenant isolation
- Validation
- Logging
- Exception handling
- Maintainability

For each finding provide:
- Issue
- Location
- Severity
- Impact
- Detection method
- Recommended fix

Also add a section:
"Architectural & Security Issues Copilot Introduced That Required Human Judgment".

### Prompting Technique

- Role-Based Prompting
- Specificity
- Constraint-Based Prompting

### Rationale

This prompt evaluated the AI-generated Project Service before adding the notification and audit layer. It helped identify tenant isolation, validation, and authorization gaps.

---

## Prompt 3 – Remediate Project Service

### Copilot Feature

Agent Mode + `@workspace`

### Prompt

@workspace

Review and refactor the Projects module to production standards based on .github/copilot-instructions.md.

Requirements:
- Implement layered architecture: Entity → Repository → Service → Controller
- Use Spring Data JPA only
- Create request/response DTOs
- Add Bean Validation
- Implement custom exceptions and global exception handling
- Add SLF4J logging
- Enforce multi-tenant isolation using organisationId
- Add authorization checks
- Add JavaDoc documentation

Generate the remediated Project Entity, Repository, DTOs, Service, Controller, and supporting classes.

### Prompting Technique

- Specificity
- Constraint-Based Prompting
- Iterative Refinement

### Rationale

This prompt refactored the contractor-generated code into a production-ready implementation aligned with the project architecture and security standards.

---

## Prompt 4 – Build Notification & Audit Service

### Copilot Feature

Agent Mode + `@workspace`

### Prompt

@workspace

Build a Notification & Audit Service on top of the remediated Project Service.

Requirements:

- Create AuditEntry and Notification entities.
- Audit entries must be immutable.
- Generate notifications on project create, update-status, and delete events.
- Support audit history filtering by project, event type, and date range.
- Implement:
  - POST /audit
  - GET /audit/{projectId}
  - GET /notifications/{userId}
  - PATCH /notifications/{id}/read

Use:
- Spring Data JPA
- DTOs
- Bean Validation
- Custom exceptions
- SLF4J logging
- Multi-tenant isolation

Generate entities, repositories, services, controllers, DTOs, and integration points.

### Prompting Technique

- Decomposition
- Specificity
- Constraint-Based Prompting

### Rationale

This prompt decomposed the service into deliverables and provided enough structure for Copilot to generate production-oriented code.

---

## Prompt 5 – Impact Analysis for Scope Change

### Copilot Feature

Ask Mode + `@workspace`

### Prompt

@workspace

Analyze the impact of the following scope change and generate IMPACT_ANALYSIS.md.

Change Request:
- Add MILESTONE_REOPENED event type
- Trigger audit logging and notifications
- Audit entries must capture actor IP address

Include:
- Affected files, modules, DTOs, services, repositories and data models
- Additive, breaking or migration impact
- Security and compliance risks
- Recommended implementation sequence
- Test impact analysis
- How Copilot Assisted This Analysis

### Prompting Technique

- Specificity
- Impact Analysis
- Constraint-Based Prompting

### Rationale

This prompt was used before implementing the change so that impact, migration requirements, privacy risks, and sequencing could be documented in advance.

---

## Prompt 6 – Generate Test Cases

### Copilot Feature

Ask Mode + `/tests`

### Prompt

/tests

Generate JUnit 5 and Mockito test cases for the Notification & Audit Service.

Cover:
1. Equal notification dispatch to all team members
2. Audit entry creation on milestone update
3. Audit immutability enforcement
4. Audit history filtering by date range
5. Audit history filtering by event type
6. Cross-tenant authorization validation

### Prompting Technique

- Specificity
- Constraint-Based Prompting

### Rationale

This prompt generated baseline test coverage for the service and ensured that the required scenarios were exercised.

---

## Copilot Features Used

- Ask Mode
- Agent Mode
- `/tests`
- `@workspace`
- `.github/copilot-instructions.md`

The assessment demonstrates use of more than two Copilot features and more than three prompting techniques.

---

## Post-Generation Corrections

### Correction 1

#### What Copilot Produced

Project retrieval logic filtered only by team identifier.

#### Problem

This did not enforce organisation-level tenant isolation.

#### Fix

Added `organisationId` to the Project entity and updated repository queries to enforce tenant filtering.

### Correction 2

#### What Copilot Produced

Project update and delete operations did not verify user ownership or permissions.

#### Problem

Users could potentially modify or delete projects they did not own.

#### Fix

Added authorization checks and organisation membership validation in the service layer.

### Correction 3

#### What Copilot Produced

Audit entries were generated without immutability enforcement.

#### Problem

Audit records could potentially be modified if future endpoints were introduced.

#### Fix

Restricted audit operations to create and read only, and documented immutability rules in both the service layer and API contracts.

### Correction 4

#### What Copilot Produced

Generated code used generic exceptions such as `IllegalArgumentException`.

#### Problem

Error handling was inconsistent and not suitable for production APIs.

#### Fix

Introduced custom exceptions and a global exception handler.

### Correction 5

#### What Copilot Produced

Generated tests primarily covered happy-path scenarios.

#### Problem

Validation failures, authorization checks, and multi-tenant boundary conditions were not covered.

#### Fix

Added negative tests, authorization tests, audit immutability tests, and tenant-isolation validation scenarios.

### Correction 6

#### What Copilot Produced

The impact analysis identified model and service changes but did not sufficiently address privacy implications of storing IP addresses.

#### Problem

Capturing IP addresses introduces compliance and data-retention concerns.

#### Fix

Added GDPR/privacy considerations, logging restrictions, and data-retention recommendations to IMPACT_ANALYSIS.md.

---

## Summary

GitHub Copilot significantly accelerated specification creation, code review, implementation, test generation, and impact analysis. However, human review was required to ensure multi-tenant security, authorization, audit immutability, compliance requirements, and architectural correctness were properly enforced throughout the solution.
