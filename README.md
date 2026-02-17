# AMS Backend

Asset Management System — Spring Boot 3 backend service.

## Tech Stack

| Component     | Technology                                 |
|---------------|--------------------------------------------|
| Framework     | Spring Boot 3.4                            |
| Language      | Java 17                                    |
| Security      | Spring Security (auth strategy TBD)        |
| Persistence   | Spring Data JPA + Hibernate                |
| Database      | PostgreSQL                                 |
| Migrations    | Flyway                                     |
| API Docs      | Springdoc OpenAPI (Swagger UI)             |
| Testing       | JUnit 5, Mockito, Testcontainers           |
| Build         | Maven                                      |

## Project Structure

```
src/main/java/com/ams/
├── config/          # Security, CORS, OpenAPI configuration
├── controller/      # REST controllers (thin API layer)
├── service/         # Business logic layer
├── repository/      # Data access layer (Spring Data JPA)
├── entity/          # JPA entities and enums
├── dto/
│   ├── request/     # Inbound DTOs with Bean Validation
│   └── response/    # Outbound DTOs (safe, no sensitive fields)
├── mapper/          # Object-to-object mapping between layers
├── exception/       # Global exception handler + custom exceptions
└── external/        # External service integrations (future)
```

## Prerequisites

- Java 17+
- Maven 3.9+
- PostgreSQL 16+
- Docker (optional, for containerised runs)

## Getting Started

### 1. Set up the database

```bash
createdb ams_dev
```

### 2. Set environment variables

```bash
export DB_USERNAME="ams"
export DB_PASSWORD="ams"
```

### 3. Run the application

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### 4. Access Swagger UI

Open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## Running Tests

```bash
# Unit tests
./mvnw test

# All tests (requires Docker for Testcontainers)
./mvnw verify
```

## Docker

```bash
# Build
docker build -t ams-backend .

# Run
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host:5432/ams \
  -e DB_USERNAME=ams \
  -e DB_PASSWORD=ams \
  -e SPRING_PROFILES_ACTIVE=prod \
  ams-backend
```

## API Endpoints

| Method | Endpoint            | Description  |
|--------|---------------------|--------------|
| GET    | `/actuator/health`  | Health check |

> **Note:** Authentication strategy is not yet decided. All endpoints are currently open. Security will be configured once the auth approach is finalised.
