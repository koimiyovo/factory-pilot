# 1. Domain-Driven Design in hexagonal Maven modules

Status: accepted

## Context

Agents and humans both change this code. The boundaries between business rules, use cases, adapters and wiring must be obvious and checked by a machine, not only by review. The business vocabulary must show in the code.

## Decision

- `domain` holds the model (aggregates, entities, value objects, domain exceptions) and the ports: primary ports are `XxxUseCase` interfaces with a single `execute` function, secondary ports are interfaces named by their role (`TaskRepository`). It depends on nothing and imports no framework.
- `application` implements each `XxxUseCase` in an `XxxService`. It depends only on `domain` and imports no framework.
- Adapters live in `infrastructure-*` modules, one per kind (`infrastructure-api`, `infrastructure-persistence`…). Each depends only on `domain`, never on `application` or another adapter module, so a route can only reach a use case through its interface.
- `main` is the composition root: the only module that depends on everything.
- Primitive values are wrapped in value objects (`@JvmInline value class`) that validate on construction. Business errors are subclasses of `InvalidValueException`, `NotFoundException` or `ConflictException`, mapped once to problem+json.
- Maven dependencies enforce the module graph at compile time; the `architecture-tests` module checks the rest with Konsist on every build.

## Consequences

A dependency pointing the wrong way does not compile or fails `./mvnw verify`. Adding a framework to `domain` or `application` needs a new ADR. Small features cost a few more files (command, use case, service, value objects); that is the price of explicit boundaries.
