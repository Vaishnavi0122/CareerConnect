# Career Connect

A Java full-stack job portal management system built with Spring Boot, JPA, MySQL, and a frontend served from the same application under the name Career Connect.

## Features

- Real multi-page frontend for login, signup, jobs, and applications
- Separate applicant and employer login/signup flows
- Server-side session-based authentication
- Employer-only job posting and job management
- Applicant-only application submission
- Continue with Google style local sign-in flow by role
- Forgot password with reset code
- Password visibility eye buttons
- Employer-owned job posts and applicant-owned applications
- Role-aware jobs and applications dashboards
- Fresh empty job/application data on startup
- Deployment-ready MySQL configuration with values already set in code
- No H2 database dependency
- Website can be used directly without Postman

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security
- MySQL Database
- HTML, CSS, JavaScript frontend

## Run the project

```bash
mvn spring-boot:run
```

Before running, make sure MySQL is installed and running.

This project is already configured for direct deployment with MySQL. No code changes are required.

Configured database settings:

- Database name: `jobportal`
- Username: `root`
- Password: `Vaish@250805`
- Port: `3306`

The application will create the `jobportal` database automatically if it does not already exist.

Then open:

- Login: http://localhost:8080/login.html
- Signup: http://localhost:8080/signup.html
- Jobs: http://localhost:8080/jobs.html
- Applications: http://localhost:8080/applications.html

## Real Website Usage

You do not need Postman to use this project.

Use the website directly:

1. Sign up as an `Employer` to post and manage jobs.
2. Sign up as an `Applicant` to browse jobs and apply.
3. Employers can review applicants, schedule interviews, and send offer or rejection updates.
4. Applicants can track interviews, application progress, and letters from the portal UI.

Postman is optional and only useful if you want to test backend APIs manually.

## Authentication Endpoints

- `POST /api/auth/signup`
- `POST /api/auth/login`
- `POST /api/auth/google`
- `POST /api/auth/forgot-password`
- `POST /api/auth/reset-password`
- `GET /api/auth/me`
- `POST /api/auth/logout`

## Job Portal Endpoints

- `GET /api/jobs`
- `GET /api/jobs/active`
- `GET /api/jobs/{id}`
- `POST /api/jobs`
- `PUT /api/jobs/{id}`
- `DELETE /api/jobs/{id}`
- `GET /api/applications`
- `GET /api/applications/{id}`
- `POST /api/applications`
- `PUT /api/applications/{id}/status`
- `DELETE /api/applications/{id}`
- `GET /api/dashboard/summary`

## Deployment

This project is ready to deploy with MySQL and no code changes.

### Build jar

```bash
mvn clean package -DskipTests
```

Run the jar:

```bash
java -jar target/jobportal-0.0.1-SNAPSHOT.jar
```

### Docker deployment

Build the jar first:

```bash
mvn clean package -DskipTests
```

Then run with Docker Compose:

```bash
docker compose up --build
```

This starts:

- MySQL on port `3306`
- Career Connect on port `8080`
