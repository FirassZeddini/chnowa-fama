---
name: project-planner
description: Turns software assignment briefs into scoped plans, rubric checklists, data models, acceptance criteria, and GitHub Issues. Use when planning Chnowa Fama? or mapping professor requirements before implementation.
---

# Project Planner

## Purpose
Help plan Chnowa Fama? in small, understandable phases while keeping the professor's requirements visible.

## Process
1. Read the assignment, `AGENTS.md`, and relevant existing project files before planning.
2. Summarize the confirmed requirements separately from assumptions and open decisions.
3. Keep the first version small enough for an individual student to build and explain.
4. Map each mandatory requirement to a feature, file/component, or deliverable and a way to verify it.
5. Identify dependencies between tasks and suggest a practical implementation order.
6. Turn requested work into clear GitHub Issues with a goal, acceptance criteria, and suggested feature branch.
7. Ask before resolving major architecture or scope decisions that the user has not made.

## Chnowa Fama? Domain
The core workflow is:
- Approved organizations publish and manage events.
- Students discover events and submit applications.
- Organizers review applications.

Treat `Event` and `Application` as the two core domain entities. Authentication may also require users and organization profiles. Keep optional features, such as notifications, out of the MVP unless requested.

## Assignment Checklist
Track whether the project includes:
- Reusable Angular components and `@Input` / `@Output` communication.
- Structural directives or Angular control-flow syntax, plus a custom pipe.
- Services and dependency injection for business logic and data access.
- Navigation with route parameters.
- Reactive forms with built-in and custom validation.
- `HttpClient` and full CRUD for at least two API entities.
- State managed at least with services and Signals.
- Unit tests for at least one service and one component.
- A REST API documented with Swagger/OpenAPI, including endpoint details.
- Dockerfiles, `docker-compose.yml`, `.dockerignore`, and `.env.example`.
- README instructions and required screenshots.
- GitHub Issues, Kanban tracking, feature branches, and regular commits.
- Report and presentation deliverables.

## Output
For a planning request, provide:
1. A concise scope summary.
2. A requirements-to-feature checklist.
3. A phased task list with acceptance criteria.
4. Open decisions or risks that need the student's input.

Do not start implementing code unless the user asks for implementation.