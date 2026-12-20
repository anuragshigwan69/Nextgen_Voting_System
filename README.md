# 🗳️ NextGen Voting System

A secure online voting platform for college elections, built with **Spring Boot**, **React** and **MySQL**.
Students register and log in with an email OTP, vote once per position, and the admin sees live results.

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![CI](https://github.com/anuragshigwan69/Nextgen_Voting_System/actions/workflows/ci.yml/badge.svg)

> This project was first built with Java Servlets and JSP, and used to run the official Computer
> Engineering department election. That original version is kept in the
> [`legacy-servlet`](https://github.com/anuragshigwan69/Nextgen_Voting_System/tree/legacy-servlet) branch.
> This branch is a full rewrite as a Spring Boot REST API with a React frontend.

## Screenshots

| Student ballot | Admin results |
|---|---|
| ![Student ballot](docs/screenshots/student-ballot.jpg) | ![Admin results](docs/screenshots/admin-results.jpg) |

![Admin overview](docs/screenshots/admin-overview.jpg)

## Features

**Students**
- Register with name, ZPRN, college email, class and division; confirm the email with a 6-digit OTP
- Two-step login: ZPRN + password, then a fresh email OTP
- Forgot password with OTP
- See every position and its candidates (with photos) and vote once per position

**Admin**
- Start, stop and reset the election
- Add and delete positions and candidates (with photo upload)
- Add students, delete a student, or remove a whole class at once
- Live results per position with vote counts, percentages and the leading candidate
- Dashboard with turnout statistics

**Security**
- Passwords hashed with **BCrypt**
- **JWT** authentication with **Spring Security**; `STUDENT` and `ADMIN` roles protect every API
- OTPs are stored hashed, expire after 5 minutes and lock after 5 wrong attempts
- One vote per student per position, enforced by the service **and** a database unique constraint
  (so two simultaneous requests can't both be counted)
- Voting is only accepted while the election is active
- No secrets in the code: database, JWT and email settings come from environment variables

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Web MVC, Spring Data JPA (Hibernate), Spring Security, JWT (jjwt), Bean Validation, Spring Mail |
| Frontend | React 19, React Router, Axios, Vite |
| Database | MySQL 8 (H2 in-memory for tests and local dev) |
| Testing | JUnit 5, Spring Boot Test, MockMvc (28 tests) |
| DevOps | Docker, Docker Compose, nginx, GitHub Actions CI |

## Architecture

```
React (Vite / nginx)  ──HTTP + JWT──►  Spring Boot REST API  ──JPA──►  MySQL
                                           │
                                           └── Gmail SMTP (OTP emails)
```

```
backend/src/main/java/com/nextgen/voting
├── controller/   REST endpoints (Auth, Public, Student, Admin)
├── service/      Business logic (AuthService, OtpService, VoteService, ElectionService, ...)
├── repository/   Spring Data JPA repositories
├── entity/       JPA entities (Student, Candidate, Position, Vote, Election, OtpToken, Admin)
├── dto/          Request/response records with validation
├── security/     Spring Security config, JWT service and filter
├── exception/    ApiException + global JSON error handler
└── config/       Startup data seeding, static file serving for photos

frontend/src
├── pages/        Home, Register, Login, ForgotPassword, StudentDashboard, AdminLogin
├── pages/admin/  Overview, Positions, Candidates, Students, Results
├── components/   Navbar, ProtectedRoute, Alert, ElectionBadge
├── api.js        Axios client (adds the JWT, handles expiry)
└── auth.jsx      Login state (React context)
```

## Run it with Docker (easiest)

Requires [Docker Desktop](https://www.docker.com/products/docker-desktop/).

```bash
cp .env.example .env        # then edit .env and set JWT_SECRET and ADMIN_PASSWORD
docker compose up --build
```

Open **http://localhost:3000**. Log in as admin at `/admin/login` with the `ADMIN_USERNAME` / `ADMIN_PASSWORD` from `.env`.

With `MAIL_ENABLED=false`, OTPs are printed in the backend log instead of emailed:

```bash
docker compose logs -f backend
```

## Run it locally for development

Requires Java 21+ and Node.js 20.19+.

**1. Backend** (no MySQL needed: the `dev` profile uses an in-memory database)

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows use `mvnw.cmd` instead of `./mvnw`. The API runs on http://localhost:8080.
The default admin is `admin` / `ChangeMe@123` (change it with the `ADMIN_PASSWORD` environment variable).

To use MySQL instead, start MySQL, then run without the `dev` profile and set `DB_URL`, `DB_USERNAME`
and `DB_PASSWORD` (defaults: `jdbc:mysql://localhost:3306/votingdb`, `root`, `root`).

**2. Frontend**

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Vite forwards `/api` calls to the backend.

## Configuration

| Variable | Purpose | Default |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | MySQL connection | `localhost:3306/votingdb`, `root`, `root` |
| `JWT_SECRET` | Signs login tokens (32+ characters) | dev-only value |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Admin account created on first start | `admin` / `ChangeMe@123` |
| `MAIL_ENABLED` | `true` to email OTPs, `false` to log them | `false` |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Gmail address and [App Password](https://myaccount.google.com/apppasswords) | empty |
| `CORS_ORIGINS` | Frontend URLs allowed to call the API | `http://localhost:5173` |
| `UPLOAD_DIR` | Folder for candidate photos | `uploads` |

## REST API

| Method | Endpoint | Who | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register and receive an email OTP |
| POST | `/api/auth/register/verify` | Public | Confirm the registration OTP |
| POST | `/api/auth/login` | Public | Check ZPRN + password and send a login OTP |
| POST | `/api/auth/login/verify` | Public | Confirm the login OTP and get a JWT |
| POST | `/api/auth/forgot-password` | Public | Send a password-reset OTP |
| POST | `/api/auth/reset-password` | Public | Reset the password with the OTP |
| POST | `/api/auth/admin/login` | Public | Admin login, returns a JWT |
| GET | `/api/public/election` | Public | Election status |
| GET | `/api/public/ballot` | Public | Positions with their candidates |
| GET | `/api/student/me` | Student | Profile and positions already voted for |
| POST | `/api/student/votes` | Student | Cast a vote `{ "candidateId": 1 }` |
| GET | `/api/admin/stats` | Admin | Dashboard numbers |
| GET/POST/DELETE | `/api/admin/students` | Admin | List, add, remove a class |
| DELETE | `/api/admin/students/{id}` | Admin | Delete one student |
| GET/POST | `/api/admin/positions` | Admin | List and add positions |
| DELETE | `/api/admin/positions/{id}` | Admin | Delete a position |
| GET/POST | `/api/admin/candidates` | Admin | List and add candidates (multipart, with photo) |
| DELETE | `/api/admin/candidates/{id}` | Admin | Delete a candidate |
| POST | `/api/admin/election/start` · `stop` · `reset` | Admin | Control the election |
| GET | `/api/admin/results` | Admin | Vote counts per position |

Errors come back as JSON: `{ "error": "You have already voted for President." }`

## Tests

```bash
cd backend
./mvnw test
```

28 JUnit tests run the real application against an in-memory database, covering registration and
OTP login, OTP expiry and lockout, password reset, voting rules (closed election, double votes,
one vote per position), the database constraint, admin-only access and file-upload validation.
GitHub Actions runs them, builds the frontend and builds both Docker images on every push.

## Authors

Anurag Shigwan, Vinayak and Kaustubh built the original Servlet/JSP version.
The Spring Boot + React rewrite is by Anurag Shigwan.
