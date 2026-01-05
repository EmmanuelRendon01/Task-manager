# Task Manager

A project and task management application built with **Spring Boot 3.2** following **Clean Architecture / Hexagonal Architecture** principles.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Running with Docker Compose](#running-with-docker-compose)
  - [Running Locally](#running-locally)
- [API Documentation](#api-documentation)
- [Test Credentials](#test-credentials)
- [API Endpoints](#api-endpoints)
- [Technical Decisions](#technical-decisions)
- [Testing](#testing)

---

## Features

- User registration and authentication with JWT
- Create and manage projects
- Create and manage tasks within projects
- Activate projects (requires at least one active task)
- Complete tasks with audit logging and notifications
- Soft delete for all entities
- Swagger/OpenAPI documentation

---

## Tech Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming language |
| Spring Boot | 3.2.0 | Application framework |
| Spring Security | 6.x | Authentication & Authorization |
| Spring Data JPA | 3.x | Data persistence |
| PostgreSQL | 15 | Database |
| JWT (jjwt) | 0.12.3 | Token-based authentication |
| MapStruct | 1.5.5 | Object mapping |
| Lombok | 1.18.30 | Boilerplate reduction |
| Springdoc OpenAPI | 2.3.0 | API documentation |
| Docker | - | Containerization |
| JUnit 5 | 5.x | Unit testing |
| Mockito | 5.x | Mocking framework |

---

## Architecture

This application follows **Clean Architecture / Hexagonal Architecture** with clear separation of concerns:

```
src/main/java/com/taskmanager/
├── domain/                    # Enterprise Business Rules
│   ├── model/                 # Domain entities (User, Project, Task)
│   ├── exception/             # Domain exceptions
│   └── repository/            # Repository interfaces (ports)
│
├── application/               # Application Business Rules
│   ├── dto/                   # Data Transfer Objects
│   ├── port/
│   │   ├── in/               # Input ports (Use Cases)
│   │   └── out/              # Output ports (Repository, Audit, Notification)
│   └── service/              # Use case implementations
│
└── infrastructure/            # Frameworks & Drivers
    ├── adapter/
    │   └── in/web/           # REST Controllers
    ├── config/               # Spring configurations
    ├── mapper/               # MapStruct mappers
    ├── persistence/
    │   ├── entity/           # JPA entities
    │   └── repository/       # JPA repositories & adapters
    └── security/             # JWT & Security configuration
```

---

## Getting Started

### Prerequisites

- **Docker** and **Docker Compose** (recommended)
- Or: **Java 17+** and **Maven 3.8+** for local development

### Running with Docker Compose

The easiest way to run the application:

```bash
# Clone the repository
git clone <repository-url>
cd "Task Manager"

# Build and start all services
docker compose up --build

# Or run in detached mode
docker compose up -d --build
```

The application will be available at:
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html

To stop the services:

```bash
docker compose down

# To also remove volumes (database data)
docker compose down -v
```

### Running Locally

```bash
# Build the application
./mvnw clean package -DskipTests

# Start PostgreSQL from docker-compose
docker compose up -d postgres

# Run the application with prod profile
SPRING_PROFILES_ACTIVE=prod ./mvnw spring-boot:run

# Or run the JAR directly
java -jar target/task-manager-0.0.1-SNAPSHOT.jar
```

---

## API Documentation

Once the application is running, access the interactive API documentation:

| Resource | URL |
|----------|-----|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |

### Using JWT in Swagger

1. Register a new user via `POST /api/auth/register`
2. Login via `POST /api/auth/login` to get the JWT token
3. Click the **"Authorize"** button in Swagger UI
4. Enter: `Bearer <your-token>`
5. Now you can test protected endpoints

---

## Test Credentials

For testing purposes, you can register a new user or use these steps:

### Register a New User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### Sample Response

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "testuser"
}
```

---

## API Endpoints

### Authentication

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register new user | No |
| POST | `/api/auth/login` | Login and get JWT | No |

### Projects

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/projects` | Create new project | Yes |
| GET | `/api/projects` | List user's projects | Yes |
| PATCH | `/api/projects/{id}/activate` | Activate a project | Yes |

### Tasks

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/projects/{projectId}/tasks` | List tasks in project | Yes |
| POST | `/api/projects/{projectId}/tasks` | Create task in project | Yes |
| PATCH | `/api/tasks/{id}/complete` | Mark task as complete | Yes |

### Notifications

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/notifications` | Get all notifications | Yes |
| GET | `/api/notifications/unread` | Get unread notifications | Yes |
| GET | `/api/notifications/unread/count` | Get unread notifications count | Yes |
| PATCH | `/api/notifications/{id}/read` | Mark notification as read | Yes |
| PATCH | `/api/notifications/read-all` | Mark all notifications as read | Yes |

---

## Technical Decisions

### 1. Clean Architecture / Hexagonal Architecture

**Decision**: Implement strict layer separation with dependency inversion.

**Rationale**:
- Domain layer has **zero dependencies** on frameworks (Spring, JPA)
- Business logic is isolated and testable without infrastructure
- Easy to swap adapters (e.g., change database, notification provider)
- Use cases represent clear business operations

### 2. JWT Stateless Authentication

**Decision**: Use JWT tokens for authentication instead of sessions.

**Rationale**:
- Stateless architecture scales horizontally
- No server-side session storage required
- Token contains user information for authorization
- Suitable for microservices and API-first design

### 3. Soft Delete Strategy

**Decision**: All deletions are logical (soft delete) using a `deleted` boolean flag.

**Rationale**:
- Data recovery is possible
- Audit trail is preserved
- Referential integrity is maintained
- Business requirement for data retention

### 4. Port/Adapter Pattern for External Services

**Decision**: Define ports (interfaces) for all external interactions.

**Rationale**:
- `AuditLogPort` and `NotificationPort` abstract external services
- Easy to implement different adapters (console, database, external API)
- Unit tests can mock ports without infrastructure
- Follows Dependency Inversion Principle

### 5. MapStruct for Object Mapping

**Decision**: Use MapStruct instead of manual mapping or ModelMapper.

**Rationale**:
- Compile-time code generation (no reflection overhead)
- Type-safe mappings with compile-time validation
- Better performance than runtime mapping libraries
- Clear separation between JPA entities and domain models

### 6. Separate JPA Entities from Domain Models

**Decision**: Maintain distinct classes for JPA entities and domain models.

**Rationale**:
- Domain models are free from JPA annotations
- Domain logic doesn't leak into persistence layer
- Easier to evolve domain and persistence independently
- Clean Architecture principle: frameworks are details

### 7. PostgreSQL for All Environments

**Decision**: Use PostgreSQL as the single database for development and production.

**Rationale**:
- Consistent behavior across all environments
- No database-specific issues between development and production
- Docker Compose provides easy PostgreSQL setup
- Spring profiles manage environment-specific configurations

### 8. Centralized Exception Handling

**Decision**: Use `@ControllerAdvice` for global exception handling.

**Rationale**:
- Consistent error responses across all endpoints
- Domain exceptions translated to appropriate HTTP status codes
- Single place to manage error response format
- Cleaner controller code without try-catch blocks

---

## Testing

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ActivateProjectServiceTest
```

### Test Structure

| Test Type | Location | Description |
|-----------|----------|-------------|
| Unit Tests | `src/test/java/.../application/service/` | Test use cases with mocked ports |
| Integration Tests | `src/test/java/.../ApplicationTests.java` | Test Spring context loading |

### Implemented Tests

| Test | Class | Type |
|------|-------|------|
| ActivateProject_WithTasks_ShouldSucceed | `ActivateProjectServiceTest` | Unit |
| ActivateProject_WithoutTasks_ShouldFail | `ActivateProjectServiceTest` | Unit |
| ActivateProject_ByNonOwner_ShouldFail | `ActivateProjectServiceTest` | Unit |
| CompleteTask_AlreadyCompleted_ShouldFail | `CompleteTaskServiceTest` | Unit |
| CompleteTask_ShouldGenerateAuditAndNotification | `CompleteTaskServiceTest` | Unit |
| CompleteTask_ByNonOwner_ShouldFail | `CompleteTaskServiceTest` | Unit |
| contextLoads | `ApplicationTests` | Integration |

---

## Author

Emmanuel Rendon Goez
