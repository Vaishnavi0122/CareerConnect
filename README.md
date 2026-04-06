# Career Connect

A Java full-stack job portal management system built with Spring Boot, JPA, H2, and a frontend served from the same application under the name Career Connect.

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

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security Crypto
- H2 Database
- HTML, CSS, JavaScript frontend

## Run the project

```bash
mvn spring-boot:run
```

Then open:

- Login: http://localhost:8080/login.html
- Signup: http://localhost:8080/signup.html
- Jobs: http://localhost:8080/jobs.html
- Applications: http://localhost:8080/applications.html
- H2 Console: http://localhost:8080/h2-console

H2 connection settings:

- JDBC URL: `jdbc:h2:mem:jobportaldb`
- Username: `sa`
- Password: leave blank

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
- `POST /api/jobs`
- `PUT /api/jobs/{id}`
- `DELETE /api/jobs/{id}`
- `GET /api/applications`
- `POST /api/applications`
- `PUT /api/applications/{id}/status`
- `GET /api/dashboard/summary`
