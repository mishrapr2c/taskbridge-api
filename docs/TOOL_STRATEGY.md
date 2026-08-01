# Tool Strategy: GitHub Copilot in the Notification & Audit Service Case Study

## Feature Usage Log

This log records how Copilot was used across the case study, why each feature was the right choice, and what happened in practice.

### 1. Ask Mode + @workspace — requirements to specification
- What I used: Ask Mode with `@workspace`
- Why this feature: Ask Mode was the right fit because the task was to transform a high-level requirement into a structured technical specification before changing code.
- What happened: Copilot generated a usable specification outline for the Notification & Audit Service, including data models, API contracts, validation rules, and security requirements. I then validated the output against the repository’s architecture instructions and adjusted it where necessary.

### 2. Ask Mode + @workspace — review of the existing Projects module
- What I used: Ask Mode with `@workspace`
- Why this feature: Ask Mode was appropriate because I wanted a repository-aware review of the existing implementation without making changes yet.
- What happened: Copilot surfaced architectural and security concerns in the initially generated Project Service, including weak tenant isolation and missing authorization checks. These findings were useful as a starting point, but I still had to validate them against the actual code and business rules.

### 3. Agent Mode + @workspace — remediation of the Projects module
- What I used: Agent Mode with `@workspace`
- Why this feature: Agent Mode was the correct tool because the task was implementational and multi-file: refactoring the service, adding DTOs, and creating supporting classes.
- What happened: Copilot produced a large amount of scaffolding quickly, including DTOs, exception classes, and controller/service structure. I reviewed and corrected the output to enforce organisation-scoped access and safer service-layer authorization.

### 4. Agent Mode + @workspace — building the Notification & Audit Service
- What I used: Agent Mode with `@workspace`
- Why this feature: Agent Mode was suitable because the work required creation of several related classes across entities, repositories, services, DTOs, and controllers.
- What happened: Copilot accelerated the initial implementation and produced a coherent layered structure. I had to refine the service logic so audit entries remained immutable and notification dispatch stayed consistent with the project lifecycle events.

### 5. /tests — generating service tests
- What I used: The `/tests` feature
- Why this feature: `/tests` was the right choice because the request was specifically to generate JUnit 5 and Mockito coverage for the Notification & Audit Service.
- What happened: Copilot generated multiple useful test scenarios, including notification dispatch and audit filtering logic. I then corrected one assertion because the implementation saves one notification per recipient rather than one batched notification.

### 6. Ask Mode + @workspace — impact analysis for scope change
- What I used: Ask Mode with `@workspace`
- Why this feature: Ask Mode was appropriate because the task was analytical rather than code-editing: assess impact before implementing the new MILESTONE_REOPENED event and IP capture requirement.
- What happened: Copilot produced a useful impact matrix covering affected files, migration concerns, and compliance implications. I had to extend the analysis to explicitly address privacy and retention risks around storing IP addresses.

### 7. Ask Mode + @workspace — documentation and PR preparation
- What I used: Ask Mode with `@workspace`
- Why this feature: Ask Mode was suitable because the task was to generate documentation artifacts such as PR descriptions and prompt logs rather than to execute code changes directly.
- What happened: Copilot produced structured markdown content for PR description and prompt documentation. I reviewed the output for accuracy and aligned it with the actual changes and test evidence.

---

## Scenario Responses

### 1. Understanding a complex 600-line legacy service in an unfamiliar codebase before wiring a new service to it
Use: Agent Mode or Ask Mode with `@workspace` and targeted code search.
Why: This scenario needs broad codebase context and the ability to inspect multiple files quickly. Copilot is useful for summarizing structure, identifying integration points, and proposing where the new service should hook in, but the final wiring still needs manual validation because legacy services often contain hidden assumptions.

### 2. Generating consistent, standards-compliant request-validation middleware across 10 existing route handlers
Use: Agent Mode with a strong, explicit prompt and repository conventions.
Why: This is a repetitive implementation task that benefits from code generation at scale, especially when the prompt includes the validation rules, exception handling, and project standards. Copilot is strong here because it can apply the same pattern across a set of handlers, but I would still review for edge cases and ensure the middleware is applied consistently.

### 3. Quickly verifying whether a JWT verification implementation correctly handles token expiry and signature tampering
Use: Ask Mode with focused code review prompts or `/tests` for test generation.
Why: This is a reasoning-and-verification task, not just a generation task. Copilot is useful for identifying likely edge cases and suggesting tests for expiry and tampering, but the final correctness should be validated with actual unit tests and cryptographic examples.

### 4. Enforcing that all commits to main pass linting and test coverage thresholds automatically, with no human intervention
Use: GitHub Actions or repository automation, not Copilot directly.
Why: Copilot is not a CI enforcement engine. The correct approach is to wire branch protection rules, quality gates, and automated workflows into the repository so that merges are blocked unless checks pass. Copilot can help draft the workflow, but enforcement must be implemented in the tooling.

### 5. Reviewing a contractor's AI-generated service module for security vulnerabilities before it reaches staging
Use: Ask Mode with a security-focused prompt and `@workspace`.
Why: This scenario needs a reviewer mindset: identify authorization gaps, unsafe defaults, and data exposure risks. Copilot is useful for surfacing likely weaknesses quickly, but human judgment is still essential because security review requires context, threat modeling, and business-rule validation.

### 6. Ensuring Copilot follows multi-tenant data isolation rules consistently across all developers and sessions
Use: Agent Mode plus repository-level instructions and a shared prompt file such as `.github/copilot-instructions.md`.
Why: Consistency across sessions depends on explicit project guidance. Copilot can follow the instruction file well, but the organization must keep those instructions centralized, reviewed, and versioned so every developer and session receives the same constraints.

---

## Limitations Encountered

### 1. Copilot proposed tenant-isolation changes that were incomplete
- What I prompted: I asked Copilot to remediate the Projects module and enforce multi-tenant isolation.
- What went wrong: The initial output suggested tenant-aware behavior, but it did not fully guarantee that project reads and writes were scoped to the requester’s organisation in every path.
- How I detected it: I reviewed the service and repository methods against the project’s multi-tenant requirement and confirmed that some access patterns still relied on incomplete or implicit assumptions.
- How I fixed it: I added organisation-aware repository queries and enforced organisation checks in the service layer.
- What I would do differently: I would give Copilot a stricter prompt that explicitly requires every read/write operation to be scoped by organisationId and to fail closed on missing tenant context.

### 2. Copilot generated tests that were slightly off relative to the implementation contract
- What I prompted: I asked Copilot to generate JUnit 5 and Mockito tests for notification dispatch and audit filtering.
- What went wrong: One test expected a single save call, but the implementation saves one notification per recipient.
- How I detected it: The first test run failed with a Mockito verification mismatch.
- How I fixed it: I adjusted the test to capture all save invocations and assert against the full dispatch set.
- What I would do differently: I would ask Copilot to mirror the intended persistence semantics explicitly, especially when the implementation uses loops or batch-like behavior.

### 3. Copilot did not fully capture the privacy implications of storing IP addresses
- What I prompted: I asked Copilot to analyze the impact of the new audit/IP requirement.
- What went wrong: The initial analysis addressed the structural change but did not place enough emphasis on privacy, data retention, and logging exposure.
- How I detected it: I reviewed the output against the project’s compliance guidance and the sensitivity of IP address data.
- How I fixed it: I expanded the impact analysis to include GDPR-style privacy concerns, retention guidance, and restrictions on logging or exposing the data.
- What I would do differently: I would explicitly instruct Copilot to treat sensitive personal data as a first-class compliance concern and to include retention, minimization, and access-control considerations in every analysis.

---

## Practical Takeaways

Copilot is most effective when used as a force multiplier for structure, repetition, and rapid drafting. It is least reliable when the task requires nuanced security judgment, business-rule correctness, or compliance-sensitive decisions. For this case study, the strongest workflow was:
1. use Copilot to scaffold and accelerate,
2. validate every architectural and security decision manually,
3. and use tests plus repository guidance to confirm the implementation rather than trust the generated output blindly.
