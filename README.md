# Factory pilot

Kotlin + Ktor REST API, Maven, Java 25, Domain-Driven Design with a hexagonal architecture.

```bash
./mvnw verify                      # tests and Konsist; installs the pre-commit hook
./mvnw ktlint:check detekt:check   # style, also run by the pre-commit hook
./mvnw ktlint:format               # fix formatting
./mvnw -pl main -am package -DskipTests && java -jar main/target/main-0.1.0-SNAPSHOT.jar
curl localhost:8080/health          # technical endpoint
curl -X POST localhost:8080/api/v1/tasks -H 'Content-Type: application/json' -d '{"title":"Buy milk"}'   # business endpoints live under /api/v{n}
```

Modules: `domain` (model, primary and secondary ports) ← `application` (services) ; `infrastructure-*` (adapters, one module each) → `domain` ; `main` wires everything.

See `CLAUDE.md` for the agent workflow and `docs/adr/` for architecture decisions.
