# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Event management REST API (README is in Portuguese): organizers register events, customers register/login and (planned) buy tickets. Java 17, Spring Boot 2.x (`javax.*` namespace, Spring Security `antMatchers`/`WebSecurityConfigurerAdapter`-less style), Spring Data JPA, PostgreSQL, JWT (jjwt), Lombok. Base package: `com.victorgabriel.eventos`.

## Commands

Use the Maven wrapper (on Windows PowerShell: `.\mvnw.cmd`; on bash: `./mvnw`).

- Run the app: `./mvnw spring-boot:run`
- Build: `./mvnw clean package`
- All tests: `./mvnw test`
- Single test: `./mvnw test -Dtest=EventosApplicationTests` (or `-Dtest=Class#method`)

**Required env var:** `JWT_SECRET` (at least 32 bytes) must be set or the app fails to start. `application.properties` maps it to `security.jwt.secret`, and `JwtSecretConfig` validates it and hands it to the static `TokenConfig`.

No linter is configured. The app needs a running PostgreSQL at `localhost:5432/gestao_eventos` (user/password `admin`/`admin`, see `src/main/resources/application.properties`); `ddl-auto=update` creates/updates tables automatically. The only existing test (`EventosApplicationTests`) is a context-load test, so it also requires the database.

## Architecture

Package-by-module layout under `modules/` (`customers`, `events`, `organizers`), each with `controllers/`, `services/`, `repositories/`, `entities/` (customers also has `dto/`). Cross-cutting code lives in `shared/`.

Request flow: controller (one class per use case, e.g. `CreateEventController`, single `handle` method) -> service (`execute` method, holds business rules) -> `I*Repository` (`JpaRepository`). Dependencies are injected with field `@Autowired`. Controllers accept JPA entities as request bodies. Customer and organizer creation return response DTOs (`CustomerResponseDTO`, `OrganizerResponseDTO`) that omit the password hash; `POST /events/` still returns the entity. `BaseEntityUser.password` is also `WRITE_ONLY` for Jackson as a second safeguard.

Key cross-file behaviors:

- **Entity-level validation/hashing:** `shared/entities/BaseEntityUser` (`@MappedSuperclass`, extended by `Customer` and `Organizer`) validates email format and BCrypt-hashes the password inside the setters. Since Jackson deserialization calls those setters, hashing and validation happen automatically when a request body is bound. Do not hash again in services.
- **Error handling:** services throw `CustomException(message, HttpStatus)`; `ControllerHandleException` (`@RestControllerAdvice`) converts it to an `ApplicationErrors` JSON body (`message`, `status`, `timestamp`).
- **Security:** `shared/security/SecurityConfig` whitelists `POST /customers/`, `POST /customers/login`, `POST /organizers/`; everything else requires authentication. `SecurityFilter` (registered before `UsernamePasswordAuthenticationFilter`) reads the `Authorization` header and calls `TokenConfig.decode`. `TokenConfig` encodes/decodes HS256 JWTs (subject = user email, issuer `EVENTS_APP`) with a secret injected at startup (see below). Login tokens are returned as `"Bearer <jwt>"` and expire after 1 minute. Authentication carries no roles/authorities, so there is no distinction between customer and organizer tokens.
- **Event ↔ Organizer:** `Event` stores `organizerId` as a plain column plus a read-only `@ManyToOne` (`insertable=false, updatable=false`) to `Organizer`.

## Current state vs. README

Only create endpoints (plus customer login) exist: `POST /customers/`, `POST /customers/login`, `POST /organizers/`, `POST /events/`. The README describes full CRUD and a `sales` module, and says only organizers can create events; none of that is implemented yet (there is no organizer login or role check).
