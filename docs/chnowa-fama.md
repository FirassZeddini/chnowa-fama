# Chnowa Fama?

## Project overview
**Chnowa Fama?** (“What’s happening?”) is a web application that helps students discover events organized for them, such as CTFs, hackathons, workshops, and training sessions. Organizations publish events, and students can apply through the platform.

## Problem
Students may hear about useful events through scattered channels and miss registration details or deadlines. Organizers need a clear way to publish events and manage applications from interested students.

## Goals
- Give students one place to discover student-focused events.
- Let organizations publish and manage their events.
- Let authenticated students apply and track their applications.
- Give organizers a way to review applications.
- Provide an API and deployment that demonstrate the course requirements.

## Users and permissions
- **Visitor:** Browse published events and view event details.
- **Student:** Sign in, apply to events, and view or withdraw their own applications.
- **Organization:** Sign in, manage its own events, and review applications to those events.
- **Administrator:** Approve organization accounts before they can publish events.

The backend must enforce permissions and ownership. Hiding a button in the frontend is not sufficient access control.

## MVP features
1. Account registration and sign-in for students and organizations.
2. Organization approval before event publication.
3. Event listing and detail pages, with useful filters such as category and date.
4. Event creation, editing, and deletion by the owning organization.
5. Student applications with a status such as pending, accepted, or rejected.
6. Application review by the organization that owns the event.
7. Form validation, clear error messages, and responsive layouts.

## Core data
- **User:** account details and role.
- **Organization:** organization profile and approval status.
- **Event:** title, description, category, dates, location or online details, application deadline, and owning organization.
- **Application:** student, event, submission date, and application status.

An event belongs to an organization. An application belongs to one student and one event. The system should prevent duplicate applications and applications submitted after the deadline.

## Planned technology
- Frontend: Angular
- Backend: Spring Boot REST API
- Database: MySQL
- Deployment: Docker Compose

Confirm exact versions and implementation choices from the existing project before making changes.

## Out of scope for the first version
Payments, chat, mobile applications, and complex recommendation features are not part of the MVP unless the scope is later agreed to change.

## Success criteria
- Students can find an event and submit an application.
- Only an approved organization can publish events.
- An organization can manage only its own events and their applications.
- The API provides CRUD for at least two entities and documents every endpoint in Swagger/OpenAPI.
- The application can be started using `docker compose up --build`.