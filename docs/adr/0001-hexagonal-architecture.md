# 1. Hexagonal architecture in four Maven modules

Status: accepted

## Context

Agents and humans both change this code. The boundaries between business rules, use cases, adapters and the HTTP layer must be obvious and checked by a machine, not only by review.

## Decision

Four modules, each depending only on the ones inside it: `domain` ← `application` ← `infrastructure` ← `app`. The domain imports no framework. Ports are interfaces in `application`; adapters implementing them live in `infrastructure`. The `architecture-tests` module checks this with Konsist on every build.

## Consequences

A dependency pointing outward fails `./mvnw verify`. Adding a framework to the domain needs a new ADR.
