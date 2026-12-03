# FORGEOPS

FORGEOPS is a local-first industrial asset and maintenance management platform. It provisions users, tracks machines, schedules and assigns maintenance work, captures technician reports, and requires manager review before a work order closes.

The repository contains exactly three business services—Auth, Asset, and Maintenance—and two supporting applications—Eureka Server and API Gateway. Maintenance Service hosts the Thymeleaf UI. No separate frontend, demo data, predictive maintenance, IoT, or QR features are included.

## Implemented features

- Admin-only creation and management of Maintenance Manager and Technician accounts, with a guarded one-time Admin bootstrap.
- BCrypt passwords, HS256 JWTs in HttpOnly cookies, role authorization, CSRF protection, optional Google OAuth2 for already provisioned users, and OTP password recovery.
- AES-256-GCM field encryption for account display names and optional machine serial numbers.
- Machine registration with sequence-backed `MCH-000001` IDs, a searchable manager directory, updates, status changes, and persisted status summaries.
- Work order creation, scheduling, pre-start updates, assignment, technician start and submission, manager approval or rework, cancellation before work starts, and per-order and per-machine history.
- Kafka event integration through transactional outboxes, idempotent consumers, bounded retry, and dead-letter topics.
- Separate Admin, Maintenance Manager, and Technician dashboards. Dashboard counts come from service databases; Maintenance references for users and machines arrive asynchronously through Kafka.
- Role-aware Spring AI chatbot on all three authenticated dashboards. It uses the local Ollama model, bounded per-user conversations, and permission-filtered live Maintenance records; it is read-only and reports provider or data-source outages clearly.
- Eureka discovery, a gateway entry point at `http://localhost:8080`, and support for two instances of each business service.

## Technology and structure

Java 25, Spring Boot 4.2, Spring Cloud 2026.0, Spring AI 2.1, PostgreSQL, Flyway, Kafka, Eureka, Spring Cloud Gateway/LoadBalancer, Spring Security, and Thymeleaf. Each business service owns a separate PostgreSQL database and follows Clean Architecture. Business services do not call one another over REST.

## Build and tests

On Windows, from this directory:

```powershell
.\mvnw.cmd test
```

Tests cover core account, OTP, encryption, asset, work-order, and chatbot behavior. Runtime integrations with PostgreSQL, Kafka, OAuth, SMTP, Eureka, and the gateway require separate local verification.

## Local setup

The applications require JDK 25, PostgreSQL with the three service databases, and Kafka. Google OAuth, SMTP, and Ollama are optional. The service configuration files read sensitive values from environment variables. Provide `DB_PASSWORD`, `ASSET_DB_PASSWORD`, `MAINTENANCE_DB_PASSWORD`, `JWT_SECRET`, `FIELD_ENCRYPTION_KEY`, `OTP_HASH_PEPPER`, `ADMIN_EMAIL`, and `ADMIN_BOOTSTRAP_PASSWORD` as needed. Optional integrations use `SMTP_USERNAME`, `SMTP_PASSWORD`, `GOOGLE_OAUTH_CLIENT_ID`, and `GOOGLE_OAUTH_CLIENT_SECRET`.

Keep real credentials and keys in a local, ignored environment file or your shell environment. They are not included in this repository. The `docs/` folder and root `AGENTS.md` are excluded by `.gitignore` and are not part of this upload.