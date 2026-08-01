# TaskBridge API

TaskBridge API is a Spring Boot-based backend for a multi-tenant B2B SaaS platform that supports project management, milestone tracking, and audit/notification workflows.

## Technology Stack

- Java 17
- Spring Boot 3.5
- Spring MVC
- Spring Data JPA / Hibernate
- MySQL
- Spring Security
- Bean Validation
- Lombok
- SLF4J with Logback
- Maven
- JUnit 5 and Mockito
- H2 for test execution

## Modules

- Projects Service: create, read, update, and delete project resources with tenant-aware authorization.
- Notification & Audit Service: record immutable audit events and generate notifications for project lifecycle changes.

## Getting Started

1. Ensure Java 17 is available in the environment.
2. Run the application with Maven Wrapper:
   - ./mvnw spring-boot:run
3. Run tests:
   - ./mvnw test
