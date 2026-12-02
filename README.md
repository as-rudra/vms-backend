# VMS Backend (Vehicle Management System)

Standalone Spring Boot REST API backend for a Vehicle Management System (VMS), built with Java 21, Spring Boot 4, Spring Data JPA, Jakarta Bean Validation, and Spring Security.

## Architecture

Layered package structure under `vms_backend.vms_backend`:

- `config` — Spring Data JPA configuration (`JpaConfig`) and stateless REST security/CORS (`SecurityConfig`)
- `entity` — JPA entities (`Vehicle`, `BaseAuditEntity`)
- `repository` — Spring Data JPA persistence layer (`VehicleRepository`, `DatabaseHealthRepository`)
- `dto` — Immutable Java `record` request/response contracts (`CreateVehicleRequest`, `UpdateVehicleRequest`, `VehicleResponse`, `HealthResponse`, `DatabaseHealthResponse`, `PagedResponse`)
- `mapper` — Entity <-> DTO mapping (`VehicleMapper`)
- `validation` — Custom Bean Validation constraints (`@ValidVehicleNumber`, `VehicleNumberValidator`)
- `service` — Transactional business rules (`VehicleService`, `HealthService`)
- `controller` — Versioned REST API entrypoints (`/api/v1/vehicles`, `/api/v1/health`)
- `exception` — Domain exceptions (`DuplicateVehicleNumberException`, `DuplicateResourceException`, `ResourceNotFoundException`, `BusinessRuleViolationException`) and `@RestControllerAdvice` (`GlobalExceptionHandler`)

## REST API Endpoints

### Vehicles (`/api/v1/vehicles`)
- `POST /api/v1/vehicles` — Create a vehicle (`201 Created`, `400 Bad Request`, `409 Conflict` on duplicate `vehicleNumber`)
- `GET /api/v1/vehicles` — List vehicles with pagination (`200 OK`)
- `GET /api/v1/vehicles/{id}` — Get vehicle by ID (`200 OK`, `404 Not Found`)
- `GET /api/v1/vehicles/by-number/{vehicleNumber}` — Get vehicle by `vehicleNumber` (`200 OK`, `404 Not Found`)
- `PUT /api/v1/vehicles/{id}` — Update a vehicle (`200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict`)
- `DELETE /api/v1/vehicles/{id}` — Delete a vehicle (`204 No Content`, `404 Not Found`)

### Health (`/api/v1/health`)
- `GET /api/v1/health` — Database & application health check (`200 OK` / `503 Service Unavailable`)

## Database Configuration (Environment-Based)

Database credentials are kept strictly out of source control. `src/main/resources/application.properties` reads connection settings from environment variables (and optionally imports a gitignored local `.env` file).

1. Copy `.env.example` to `.env` (already in `.gitignore`) or export the variables in your shell:

```bash
DB_URL=jdbc:mysql://localhost:3306/vms_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password
```

2. Optional configuration variables:
   - `SERVER_PORT` (default `8080`)
   - `DB_DRIVER` (default `com.mysql.cj.jdbc.Driver`)
   - `JPA_DDL_AUTO` (default `none`)
   - `JPA_SHOW_SQL` (default `false`)
   - `DB_POOL_MAX_SIZE` (default `10`), `DB_POOL_MIN_IDLE` (default `2`), `DB_POOL_CONNECTION_TIMEOUT_MS` (default `30000`)
   - `CORS_ALLOWED_ORIGIN_PATTERNS` (default `http://localhost:*,http://127.0.0.1:*`)

Automated tests use an in-memory H2 database configured in `src/test/resources/application.properties`.

## Health Check Endpoint

- `GET /api/v1/health`
  - Returns `200 OK` with database product/version metadata when the SQL database is reachable via JPA/JDBC.
  - Returns `503 Service Unavailable` when the database connection check fails.

## Build, Test & Run

```bash
./mvnw clean test
./mvnw spring-boot:run
```
