# Chnowa Fama?

Chnowa Fama? is an event discovery and application platform for students. Approved student organizations publish events, students find and apply to them, and organizers review applications.

## Features

- Browse events and filter the list by search text, category, price, and sort order.
- View event details and application deadlines.
- Register and sign in as a student or organization.
- Apply to events, track application status, and withdraw pending applications.
- Create, edit, and delete events as an approved organization.
- Review applications for an organization’s own events.
- Browse approved organizations.
- Protect API actions by account role and resource ownership.
- Expose the REST API through Swagger UI.

## Technology

- **Frontend:** Angular 21, TypeScript, RxJS, Bootstrap
- **Backend:** Java 25, Spring Boot 3.5.16, Spring Security, Spring Data JPA
- **Database:** MySQL 8.4 with Flyway migrations
- **API documentation:** OpenAPI 3 / Swagger UI
- **Deployment:** Docker Compose, Nginx

## Swagger UI

The API documentation describes the endpoints, request parameters, request bodies, response codes, and JWT authentication.

![Chnowa Fama? Swagger UI screenshot](docs/screenshots/swagger-ui.png)

Open Swagger after starting the application at <http://localhost:8080/swagger>. To call protected endpoints, sign in with `/api/auth/login`, copy the returned access token, and select **Authorize** in Swagger UI.

## Run with Docker

### Prerequisites

- Docker Desktop with Docker Compose enabled.
- Available host ports `4200` and `8080`. If either is busy, change `FRONTEND_HOST_PORT` or `BACKEND_HOST_PORT` in `.env`.

### Configure and start

From the repository root, copy the safe example environment file:

```powershell
Copy-Item .env.example .env
```

Edit `.env` before starting. Replace the example MySQL passwords and `JWT_SECRET` with values for your local setup. `JWT_SECRET` must be at least 32 characters. Keep `.env` private; it is ignored by Git.

To create the initial administrator account, set both `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` in `.env`. Leave both blank if you do not need an administrator account.

Build and start the frontend, API, and database:

```powershell
docker compose up --build
```

The first build downloads images and dependencies and may take a few minutes. Compose waits for MySQL and the backend health checks before starting dependent services.

### URLs

- **Application:** <http://localhost:4200>
- **Swagger UI:** <http://localhost:8080/swagger>
- **API health:** <http://localhost:8080/api/health>

The Angular app is served by Nginx. Nginx forwards `/api/` requests to the backend container and falls back to Angular for client-side routes. MySQL is available to the other containers on the Compose network and is not published to a host port.

### Stop and database persistence

Stop the services with:

```powershell
docker compose down
```

MySQL data is kept in the `mysql_data` Docker volume across restarts. To also permanently delete the database data:

```powershell
docker compose down -v
```

## API overview

The complete, current API reference is available in Swagger UI. Main endpoint groups include:

| Area | Example endpoints | Access |
|---|---|---|
| Authentication | `POST /api/auth/register/student`, `POST /api/auth/register/organization`, `POST /api/auth/login`, `GET /api/auth/me` | Registration and login are public; `/me` requires authentication |
| Events | `GET /api/events`, `GET /api/events/{id}`, `POST /api/events`, `PUT /api/events/{id}`, `DELETE /api/events/{id}` | Browsing is public; event management requires the owning approved organization |
| Student applications | `POST /api/events/{eventId}/applications`, `GET /api/applications/me`, `PATCH /api/applications/{applicationId}/withdraw` | Student account |
| Organizer application review | `GET /api/organizer/applications`, `PATCH /api/organizer/applications/{applicationId}/decision` | Approved organization; limited to its own events |
| Organizations | `GET /api/organizations`, `GET /api/admin/organizations`, `PATCH /api/admin/organizations/{id}/approval` | Approved directory is public; administration requires an admin account |
| Health | `GET /api/health` | Public |

Events support full CRUD. Applications follow the project workflow: students submit and withdraw pending applications, while the owning organization accepts or rejects them.

## Run tests locally

### Frontend

Requires Node.js and npm. From the repository root:

```powershell
cd frontend
npm ci
npm test -- --watch=false
npm run build
```

### Backend

Requires JDK 25. The Maven wrapper is included, so a separate Maven installation is not needed. From the repository root:

```powershell
cd backend
.\mvnw.cmd test
```

On macOS or Linux, use `./mvnw test` instead.

## Repository structure

```text
.
├── backend/       Spring Boot REST API, database migrations, and tests
├── frontend/      Angular application, Nginx configuration, and Dockerfile
├── docs/          Project brief, course requirements, and screenshots
├── deliverables/  Project reference materials
├── rapport/       Report deliverable
├── presentation/  Presentation deliverable
├── docker-compose.yml
├── .dockerignore
├── .env.example
└── README.md
```

## GitHub project workflow

The course requires a GitHub repository in the course organization, a feature branch for each task, regular descriptive commits, Issues, and Pull Requests. It also requires a GitHub Project named **Suivi du projet - Chnowa Fama?** with the columns **Backlog**, **À faire**, **En cours**, **En revue**, and **Terminé**. Track each task as an Issue with an assignee, description, due date, and status.

## References

- [Angular documentation](https://angular.dev/)
- [Spring Boot documentation](https://docs.spring.io/spring-boot/index.html)
- [Docker Compose documentation](https://docs.docker.com/compose/)
- [MySQL documentation](https://dev.mysql.com/doc/)

Add citations here for any external code, designs, or assets used in the project.
