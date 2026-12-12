# Project instructions

This project is built with the software factory (`kotlin-factory` plugin). Its rules load at the start of every session.

## Build

- Java 25, Maven wrapper: `./mvnw verify` runs the tests and the Konsist architecture tests. It must pass before any PR. It also installs the git hooks (`core.hooksPath=.githooks`).
- Style: the pre-commit hook runs ktlint and detekt on the Kotlin files of each commit (CLI jars fetched once into `target/lint-tools`). Fix with `./mvnw ktlint:format`. CI runs the same checks as a backstop.
- Modules, from the inside out: `domain` (pure Kotlin, no framework), `application` (use cases and ports), `infrastructure` (adapters implementing the ports), `app` (Ktor wiring and HTTP). `architecture-tests` enforces the layering and the coding conventions.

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
