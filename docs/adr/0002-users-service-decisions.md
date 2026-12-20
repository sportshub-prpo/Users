# ADR-0002: Users service decisions

- **Status:** Accepted
- **Date:** 2026-12-15
- **Owner:** Kristjan

## Context

ADR-0001 gives the `users` service (port `8085`, database `users_db`) user profiles, roles and notification channel settings. It also says that Keycloak handles login and roles, and that services pass only UUIDs between them. This ADR records the choices inside the service that ADR-0001 leaves open.

## Decisions

1. **No login endpoints.** Keycloak does login and logout. The older SportHub README lists `POST /login` and `POST /logout`; ADR-0001 replaces those.
2. **UUID ids.** The user id is a UUID. Once Keycloak is connected, the profile id is the token's `sub` claim, so the profile and the login always share one id.
3. **Roles.** `STUDENT`, `TRAINER`, `MANAGER`.
   - Anyone may register as `STUDENT` or `TRAINER`.
   - `MANAGER` is never accepted from a request. It is granted only in Keycloak.
4. **No role switching in v1.** The role is set once at registration. `PATCH /users/me` does not accept `role`. Switching later would need the users service to update Keycloak too, so that the role in tokens matches.
5. **A public view for lookups by id.** `GET /users/{userId}` returns `PublicUser` (id, name, role) without the email. The email is only in `GET /users/me` and in `GET /users/{userId}/contact` (for `notifications`; path and field names agreed with its owner).
6. **Lost updates.** The entity's `@Version` is sent as an `ETag`. `PATCH /users/me` requires `If-Match`: missing → `428`, stale → `412`.
7. **Errors.** RFC 9457 Problem Details (`application/problem+json`). Validation errors → `422` with an `errors` list.
8. **Contract location.** `users-api/src/main/openapi/openapi.yaml`, the same as `reservations`, so the generator configuration can be shared. This differs from the `openapi/openapi.yaml` path in ADR-0001.
9. **Modules.** `users-api`, `users-services` (no JPA), `users-persistence`.
   - `persistence` implements a repository interface defined in `services`.
   - `api` depends on `persistence` only at runtime scope, so API code cannot use entities.
10. **Keycloak setup.** The users owner prepares the Keycloak realm (roles, clients, test users) and the compose file. Each service adds token checking (`quarkus-oidc`) itself.
11. **No email change in v1.** The email is set once at registration. `PATCH /users/me` does not accept `email`, because this service cannot verify a new address, and a change made only here would no longer match the email in Keycloak. Changing it later would need to go through Keycloak, which can verify the address.

## Consequences

- Other services must use UUID user ids. `reservations` currently uses `Long userId` and needs to change.
- Becoming a `MANAGER` is a manual step in Keycloak.
- Until Keycloak is added, the "current user" is a fixed development UUID from configuration.
