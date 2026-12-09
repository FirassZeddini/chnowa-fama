---
name: docker-delivery
description: Plans or implements Dockerfiles, Docker Compose, environment examples, and container run instructions for Angular and REST API projects. Use when containerizing or documenting Chnowa Fama?.
---

# Docker Delivery

## Purpose
Help the project run consistently with the assignment's required command:

`docker compose up --build`

## Before Working
1. Inspect the repository structure, frontend and backend frameworks, versions, and existing Docker files.
2. Preserve the chosen stacks and existing working configuration.
3. Identify which services are required. Include a database only if the application uses one.

## Required Deliverables
Check for:
- A multi-stage Angular frontend Dockerfile: Node build stage followed by an Nginx runtime stage.
- An API Dockerfile appropriate for the backend framework.
- A root `docker-compose.yml` that starts the frontend, API, and database if applicable.
- A `.dockerignore` that excludes dependencies, build output, local configuration, and other unnecessary files.
- A `.env.example` containing variable names and safe placeholder values, never real secrets.
- README instructions listing prerequisites, the launch command, and application/API/Swagger URLs.

## Implementation Guidelines
- Use the project's actual build and start commands; verify them from its manifests and configuration.
- Configure the frontend to reach the API correctly from the browser in the containerized setup.
- Configure Angular routing fallback in Nginx when required for direct navigation to client-side routes.
- Use service names for container-to-container communication; do not assume `localhost` refers to another container.
- Avoid putting credentials in Dockerfiles, Compose files, source code, or committed environment files.
- Add health checks or startup readiness handling when needed; service start order alone does not guarantee readiness.
- Keep development-only tools and files out of production images where practical.

## Verification
When possible, verify the Compose configuration and build the services. Report what was actually checked and any remaining manual steps. Never claim that the full stack works unless it has been run and checked.