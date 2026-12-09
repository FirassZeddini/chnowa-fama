---
name: rest-api-swagger
description: Designs or implements REST APIs, CRUD endpoints, validation, and Swagger/OpenAPI documentation. Use when working on the Chnowa Fama? backend or documenting its API.
---

# REST API and Swagger

## Purpose
Help build a predictable REST API for events and student applications, and ensure the API is documented well enough to use and demonstrate.

## Before Working
1. Inspect the existing backend, its framework, version, and conventions.
2. Use the backend stack already chosen by the student; do not switch frameworks without asking.
3. Confirm whether the user wants a design, implementation, or review.

## API Guidelines
- Keep request handling, business rules, and persistence organized according to the existing framework.
- Define and validate request and response data explicitly.
- Return appropriate HTTP status codes and useful error responses.
- Keep server-side validation authoritative; frontend validation is not a substitute.
- Design CRUD operations for at least `Event` and `Application`.
- Check authentication, role, and resource ownership on protected operations.
- Do not expose password hashes, tokens, or other sensitive values in API responses.
- Avoid adding dependencies unless the project needs them.

## Swagger / OpenAPI
Document every endpoint with:
- A clear summary and description.
- Path and query parameters, including whether they are required.
- Request body schema and validation expectations, when applicable.
- Successful response schemas and status codes.
- Relevant error responses and status codes.
- Authentication requirements for protected endpoints.

Keep the generated Swagger UI reachable at the project's configured `/swagger` or `/api-docs` URL. Do not claim an endpoint is documented or working unless you have checked it.

## Teaching
Explain the endpoint's purpose, the HTTP method and status codes used, and where validation and authorization happen. Keep explanations beginner-friendly and do not generate the entire backend as one unexplained block.