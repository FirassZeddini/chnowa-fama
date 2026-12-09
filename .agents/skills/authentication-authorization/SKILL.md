---
name: authentication-authorization
description: Plans or implements sign-in, roles, protected routes, and resource authorization for web applications. Use for Chnowa Fama? student and organization accounts, event publishing, and application access.
---

# Authentication and Authorization

## Purpose
Help protect Chnowa Fama? so students and organizations can use the features intended for their account type.

## Core Roles
Use the roles that the existing project needs:
- `STUDENT`: browse events and manage their own applications.
- `ORGANIZER`: manage events and review applications for their own organization.
- `ADMIN`: optionally approve organization accounts and handle platform administration.

Do not add roles or workflows that are not needed without explaining why.

## Security Rules
1. Inspect the current authentication setup and framework before changing it.
2. Use established framework features or reputable libraries; do not invent password hashing, token, or encryption schemes.
3. Store password credentials using the backend framework's supported secure password-hashing mechanism. Never store plaintext passwords.
4. Keep secrets out of source control. Read sensitive configuration from environment variables and provide safe placeholders in `.env.example`.
5. Enforce authentication, roles, and resource ownership on the backend for every protected API operation.
6. Treat Angular route guards as a user-experience feature, not as the security boundary. The API must still reject unauthorized requests.
7. An organizer must not modify another organization's events or view its applications.
8. A student must not change another student's applications.
9. Return appropriate unauthorized or forbidden responses without exposing private account data.
10. Collect only the account data needed for the app's purpose.

## Teaching and Verification
Explain the difference between authentication (who signed in) and authorization (what they may do). Suggest focused tests for signed-out users, each role, and attempts to access another user's resources. Never claim access control is secure based only on hiding a button in the UI.