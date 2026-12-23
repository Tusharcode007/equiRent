# Campus Equipment Lending

A Spring Boot API for campus lending desks and the equipment each desk manages.

**Status:** phase 1 of 4 complete. The database layer works; the REST endpoints arrive in phases 2 and 3.

## Run it

You need JDK 17 or newer. Maven is not required.

```bash
./mvnw spring-boot:run
```

The application starts on http://localhost:8080. On Windows, use `mvnw.cmd`.

## Test it

```bash
./mvnw test
```

Tests use their own temporary databases and never touch your data.

## Database

The application uses H2 stored in `./data`, created on first run, so there is nothing to install. Records survive a restart. To start fresh, stop the application and delete the `data` folder.

## Documents

| Document | Answers |
|---|---|
| [Requirements](docs/REQUIREMENTS.md) | What are we building? |
| [Technical design](docs/TECHNICAL.md) | How is it built, and why that way? |
| [Plan](docs/PLAN.md) | What is done, and what is next? |
| [Traceability](docs/TRACE.md) | Where is each requirement implemented and tested? |
| [Changelog](CHANGELOG.md) | What changed in each phase? |
