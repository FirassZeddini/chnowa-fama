---
name: spring-boot-backend
description: Builds, explains, or reviews Java Spring Boot backends, including REST controllers, services, repositories, validation, and configuration. Use when developing Chnowa Fama?'s API with Spring Boot.
---

# Spring Boot Backend

## Purpose
Help build a maintainable Spring Boot API for Chnowa Fama? while explaining the code and framework concepts.

## Before Working
1. Inspect the existing project structure, `pom.xml` or `build.gradle`, Java version, Spring Boot version, and established patterns.
2. Follow the project's existing conventions. Do not change Java or Spring versions or add dependencies without a clear need.
3. Confirm whether the user wants an explanation, design, implementation, or review.

## Implementation Guidelines
- Keep responsibilities clear: controllers handle HTTP, services contain business logic, and repositories handle persistence.
- Use request and response DTOs rather than exposing persistence entities directly from API endpoints.
- Use Spring's validation support for incoming data and return useful validation errors.
- Use constructor injection for dependencies.
- Define clear entity relationships for the domain, such as an `Event` belonging to an `Organization` and an `Application` linking a `Student` to an `Event`.
- Avoid putting business rules in controllers or persistence entities.
- Enforce role checks and resource ownership on the backend for protected operations.
- Keep secrets and environment-specific configuration out of source control.
- Follow the project's existing error-handling and logging patterns.

## API Documentation
When asked to build or change an endpoint, include the information needed for complete OpenAPI/Swagger documentation: purpose, parameters, request and response schemas, validation, status codes, and authentication requirements. Use the existing OpenAPI tooling if configured; do not add another documentation library without checking first.

## Verification and Teaching
Explain the purpose of each Spring layer and important annotations in beginner-friendly language. Run the smallest relevant build or test command when possible and report the actual result. Never claim code compiled or tests passed unless you ran them.