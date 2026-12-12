# Ktor API template

Kotlin + Ktor REST API, Maven, Java 25, hexagonal architecture.

```bash
./mvnw verify                      # tests and Konsist; installs the pre-commit hook
./mvnw ktlint:check detekt:check   # style, also run by the pre-commit hook
./mvnw ktlint:format               # fix formatting
./mvnw -pl app -am package -DskipTests && java -jar app/target/app-0.1.0-SNAPSHOT.jar
curl localhost:8080/health
```

See `CLAUDE.md` for the agent workflow and `docs/adr/` for architecture decisions.
