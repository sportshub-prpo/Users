# Users

The **users** microservice for **Sports Hub**, our web app for booking sports courts and signing up for trainer-led activities.

| | |
|---|---|
| Owner | Kristjan |
| Port | `8085` |
| Database | `users_db` (PostgreSQL) |
| Base path | `/v1` |

## What it does

- Stores user profiles (name, email) and each user's role: `STUDENT`, `TRAINER` or `MANAGER`.
- Stores notification channel settings (email and in-app on or off).
- Gives other services what they need about a user:
  - `notifications` reads a user's email and channel settings.
  - `activities` looks up trainers.

Login is **not** done here: Keycloak (OIDC/JWT) handles it, as decided in ADR-0001. That is why there is no `/login` or `/logout`.

## API

Contract-first, OpenAPI 3.1: [`users-api/src/main/openapi/openapi.yaml`](users-api/src/main/openapi/openapi.yaml).

| Method | Path | Purpose |
|---|---|---|
| POST | `/users` | Register a profile (role `STUDENT` or `TRAINER`) |
| GET | `/users/me` | Your own profile, with `ETag` |
| PATCH | `/users/me` | Change your profile; requires `If-Match` |
| GET | `/users/{userId}` | Public view of a user (no email) |
| GET | `/users/{userId}/notification-settings` | Email and channel settings, for `notifications` |

Errors use RFC 9457 Problem Details (`application/problem+json`).

## Modules

| Module | Contents |
|---|---|
| `users-api` | Quarkus app: REST resource, DTO mapping, exception mappers, the OpenAPI contract |
| `users-services` | Business logic and the domain model; no JPA |
| `users-persistence` | JPA entities, repository, Liquibase migrations |

## Run

Requires Java 25 and a running Docker (Quarkus Dev Services starts PostgreSQL).

```bash
./mvnw quarkus:dev -pl users-api -am
```

- Swagger UI: http://localhost:8085/q/swagger-ui
- OpenAPI: http://localhost:8085/q/openapi

## Test

```bash
./mvnw verify
```

## Lint and mock the contract

```bash
npx @stoplight/spectral-cli lint users-api/src/main/openapi/openapi.yaml
npx @stoplight/prism-cli mock users-api/src/main/openapi/openapi.yaml
```

## Decisions

- [ADR-0001: Architecture and tech stack](https://github.com/sportshub-prpo/Payments/blob/main/docs/adr/0001-architecture-and-stack.md) (team)
- [ADR-0002: Users service decisions](docs/adr/0002-users-service-decisions.md)
