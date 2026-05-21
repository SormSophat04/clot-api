# Clot API

Spring Boot backend for an e-commerce workflow (auth, users, products, categories, cart, and related resources).

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Web, Spring Data JPA, Spring Security
- PostgreSQL
- JWT (jjwt)
- MapStruct + Lombok
- Maven

## Project Structure

```text
src/main/java/com/ecm/clot_api
  config/        -> application and schema configuration
  controller/    -> REST endpoints
  dto/           -> request/response payloads
  entity/        -> JPA entities
  exception/     -> global exception handling
  jwt/           -> JWT filters and token service
  mapper/        -> MapStruct mappers
  repository/    -> Spring Data repositories
  security/      -> Spring Security configuration
  service/       -> service contracts and implementations
```

## Prerequisites

- Java 21
- PostgreSQL running locally (or reachable remotely)

## Environment Variables

The app reads configuration from environment variables (with safe local defaults where possible).

| Variable | Purpose | Default |
| --- | --- | --- |
| `SERVER_PORT` | HTTP port | `8080` |
| `DB_URL` | JDBC URL | `jdbc:postgresql://localhost:5432/clot_ecommerces` |
| `DB_USERNAME` | DB username | `postgres` |
| `DB_PASSWORD` | DB password | empty |
| `JPA_DDL_AUTO` | Hibernate ddl mode | `update` |
| `JWT_SECRET` | JWT signing secret | `replace-with-secure-secret` |
| `JWT_EXPIRATION_MS` | JWT expiration in ms | `86400000` |
| `JWT_ISSUER` | JWT issuer | `clot-api` |
| `MAIL_HOST` | SMTP host | `smtp.gmail.com` |
| `MAIL_PORT` | SMTP port | `587` |
| `MAIL_USERNAME` | SMTP username | empty |
| `MAIL_PASSWORD` | SMTP password | empty |
| `TWILIO_ACCOUNT_SID` | Twilio account SID | empty |
| `TWILIO_AUTH_TOKEN` | Twilio auth token | empty |
| `TWILIO_PHONE_NUMBER` | Twilio sender number | empty |

PowerShell example:

```powershell
$env:DB_PASSWORD="your-db-password"
$env:JWT_SECRET="a-long-random-secret-value"
$env:MAIL_USERNAME="your-mail-user"
$env:MAIL_PASSWORD="your-mail-password"
```

## Run Locally

```powershell
.\mvnw.cmd spring-boot:run
```

## Run Tests

```powershell
.\mvnw.cmd test
```

## API Documentation

When the app is running:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Notes

- Keep secrets only in environment variables or a secure secret manager.
- `HELP.md` is the generated Spring initializer help file; `README.md` is the project-facing documentation.
