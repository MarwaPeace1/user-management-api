# User Management API

A portfolio-grade REST API built with Java 21, Spring Boot, Spring Security, JWT and PostgreSQL. It demonstrates authentication, role-based authorization, CRUD operations, database migrations, validation, API documentation and unit testing.

## Features

- User registration and login with signed JWT access tokens.
- Password hashing with BCrypt; passwords are never returned by the API.
- Role-based access control (`ROLE_USER`, `ROLE_ADMIN`). Public registration always creates a `ROLE_USER` account.
- User profile endpoint for the authenticated account.
- Admin-only user listing, lookup, update and deletion.
- PostgreSQL persistence with Flyway migrations.
- Request validation and consistent HTTP problem responses.
- Swagger UI and automated unit tests.
- PostgreSQL local environment with Docker Compose.

## Architecture

```text
HTTP Client
    |
    v
REST Controllers ---- DTO validation
    |
    v
Services ------------ Business rules
    |
    v
Spring Data JPA ------ Repositories
    |
    v
PostgreSQL <---------- Flyway migrations

Spring Security filter chain
    +-- JWT authentication filter
    +-- BCrypt password encoder
    +-- Method security (@PreAuthorize)
```

## Requirements

- Java 21
- Maven 3.9+
- Docker Desktop / Docker Engine

## Run locally

1. Start PostgreSQL:

```bash
docker compose up -d postgres
```

2. Start the API:

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080`. Flyway creates the database schema automatically.

3. Open Swagger UI:

`http://localhost:8080/swagger-ui.html`

4. Run tests:

```bash
mvn test
```

## API reference

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a standard user |
| POST | `/api/auth/login` | Public | Authenticate and receive a JWT |
| GET | `/api/users/me` | Authenticated | Get current user profile |
| GET | `/api/users` | ADMIN | List all users |
| GET | `/api/users/{id}` | ADMIN | Get user by ID |
| PUT | `/api/users/{id}` | ADMIN | Update user details and role |
| DELETE | `/api/users/{id}` | ADMIN | Delete user |

### Register

`POST /api/auth/register`

```json
{
  "firstName": "Alex",
  "lastName": "Morgan",
  "email": "alex@example.com",
  "password": "ChangeMe123!"
}
```

Registration assigns `ROLE_USER` on the server. Clients cannot choose their own role.

### Login

`POST /api/auth/login`

```json
{
  "email": "alex@example.com",
  "password": "ChangeMe123!"
}
```

Use the returned token on protected endpoints:

```http
Authorization: Bearer <accessToken>
```

### Promote a user to ADMIN (local development)

There is intentionally no public endpoint for granting administrator privileges. After registering a test account, promote it manually in the local database:

```sql
UPDATE users SET role = 'ROLE_ADMIN' WHERE email = 'alex@example.com';
```

Log in again to receive a token containing the updated role claim. The API reloads current authorities from the database when authenticating each request.

## Configuration

Configuration is externalized through environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/user_management` | JDBC URL |
| `DB_USERNAME` | `app_user` | Database username |
| `DB_PASSWORD` | `app_password` | Database password |
| `JWT_SECRET` | Local development key | HMAC signing key (minimum 32 bytes) |
| `JWT_EXPIRATION_MS` | `3600000` | Token lifetime in milliseconds |

For anything beyond local development, set a strong secret through a secret manager/environment variable, use HTTPS, configure CORS for trusted origins, and never commit credentials.

## Project structure

```text
src/main/java/com/portfolio/usermanagement/
├── config/       # Spring Security configuration
├── controller/   # REST endpoints
├── dto/          # Request and response objects
├── entity/       # JPA entities and roles
├── exception/    # API exception handling
├── repository/   # Database access
├── security/     # JWT filter and token service
└── service/      # Business logic

src/main/resources/
├── application.yml
└── db/migration/ # Flyway SQL migrations

src/test/java/    # Unit tests
```

## Security notes and next improvements

This is an educational portfolio project, not a production-ready identity platform. Recommended next steps include refresh-token rotation and revocation, rate limiting on authentication endpoints, audit logging, CORS allow-list configuration, integration tests using Testcontainers, and CI quality gates. The default local database credentials and JWT secret are for development only.

## Author

**Your Name** — Java Backend Developer | Spring Boot | REST APIs | PostgreSQL

Replace this section with your GitHub profile and contact links before publishing.

## License

MIT — see [LICENSE](LICENSE).
