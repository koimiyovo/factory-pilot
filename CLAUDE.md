# Project instructions

This project is built with the software factory (`factory-core`, `kotlin-core` and `kotlin-api-factory` plugins). Their rules load at the start of every session.

## Build

- Java 25, Maven wrapper: `./mvnw verify` runs the tests and the Konsist architecture tests. It must pass before any PR. It also installs the git hooks (`core.hooksPath=.githooks`).
- Style: the pre-commit hook runs ktlint and detekt on the Kotlin files of each commit (CLI jars fetched once into `target/lint-tools`). Fix with `./mvnw ktlint:format`. CI runs the same checks as a backstop.
- Commits: the message starts with `[<branch>] ` (`[feature/42-create-ticket] Reject a blank title`). The `prepare-commit-msg` hook adds it, the `commit-msg` hook checks it.
- Modules (Domain-Driven Design, hexagonal; see the `hexagonal-architecture` and `domain-driven-design` skills and `docs/adr/`):
  - `domain`: pure Kotlin. `model` (aggregates, entities, value objects, domain exceptions), `port.primary` (`XxxUseCase` interfaces with their `Command`/`Query`), `port.secondary` (interfaces the domain needs, named by role: `TaskRepository`, `Clock`).
  - `application`: one `XxxService` per `XxxUseCase` (`CreateTaskUseCase` → `CreateTaskService`). Plain Kotlin, no framework.
  - `infrastructure-*`: one module per kind of adapter, depending only on `domain`: `infrastructure-api` (Ktor routes, DTOs, problem details), `infrastructure-system` (process-level adapters), and new ones as needed (`infrastructure-persistence`, `infrastructure-notification`…).
  - `main`: the only module that sees everything; it wires services and adapters and starts the server.
  - `architecture-tests`: Konsist checks of the layering, the DDD conventions and the coding conventions.
- Values: no primitive (`String`, `Int`, `UUID`, `Instant`…) in entities, commands, queries or port signatures; wrap them in `@JvmInline value class` value objects that validate in `init`.
- HTTP: business routes go under `/api/v{n}` in `infrastructure-api/.../ApiRoutes.kt` (see the rest-api-design skill); `RoutesVersioningTest` enforces it. Domain exceptions (`InvalidValueException`, `NotFoundException`, `ConflictException`) become problem+json 400/404/409 in `ProblemDetails.kt`.

## Workflow

1. Specify with `/mattpocock-skills:grill-me`, then `/mattpocock-skills:to-spec`.
2. Split with `/mattpocock-skills:to-tickets` (GitHub issues, vertical slices, Given-When-Then acceptance criteria).
3. Add the `agent:implement` label to one ticket: the Agent workflow implements it and opens a PR. Only a human adds this label. (`ready-for-agent`, set by the spec and ticket skills, only means the ticket is ready; it starts nothing.)
4. CI and the Review workflow check the PR. A human merges.

## Agent skills

### Issue tracker

Issues and specs live as GitHub issues on koimiyovo/factory-pilot, driven with the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Default vocabulary: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: one `GLOSSARY.md` and `docs/adr/` at the repo root. See `docs/agents/domain.md`.
