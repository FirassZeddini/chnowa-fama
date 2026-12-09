---
name: testing-and-quality
description: Plans, writes, or reviews focused unit and integration tests for Angular components, services, and REST APIs. Use when verifying Chnowa Fama? features or meeting the assignment's testing requirements.
---

# Testing and Quality

## Purpose
Help the student verify behavior and understand what each test proves.

## Before Testing
1. Inspect the existing test setup and project conventions.
2. Identify the smallest relevant test command; do not install tools unless required.
3. Confirm the behavior or requirement being tested.

## Test Priorities
The assignment requires at least:
- One unit test for an Angular service.
- One unit test for an Angular component.

For the service test, prefer verifying meaningful behavior such as making an HTTP request, handling a response, or reporting an error. Use the project's existing HTTP testing utilities.

For the component test, verify user-visible behavior such as rendering event data, responding to an interaction, or showing validation feedback. Use the project's existing component testing conventions.

When relevant, also suggest API tests for:
- Successful CRUD operations.
- Invalid request data.
- Signed-out or wrong-role requests.
- Attempts to modify another user's resource.

## Test Guidelines
- Test behavior and outcomes rather than private implementation details.
- Keep tests focused and readable.
- Use representative test data without real personal information or credentials.
- Do not rewrite unrelated tests or change application behavior just to satisfy a brittle test.
- Run the targeted tests when possible and report the exact command and outcome.
- If tests cannot be run, say why; never claim they passed.

## Teaching
For each test, explain the scenario, expected result, and why it matters. Prefer a few meaningful cases over many repetitive tests.