# Campus Equipment Lending

A Spring Boot API for campus lending desks and the equipment each desk manages.

**Status:** the profiles API is complete. The listings API is next.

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

## Profiles API

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/api/profiles` | Create a lending desk | 201 |
| GET | `/api/profiles` | List all desks | 200 |
| GET | `/api/profiles/{id}` | Get one desk | 200 |
| PUT | `/api/profiles/{id}` | Replace all editable fields | 200 |
| PATCH | `/api/profiles/{id}` | Change only the supplied fields | 200 |
| GET | `/api/profiles/search?tag=media` | Find desks by tag | 200 |

```bash
curl -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{"name":"Media Lab Lending Desk","email":"media-desk@example.test","description":"Camera and audio equipment","tags":["media"]}'
```

```json
{"id":1,"name":"Media Lab Lending Desk","email":"media-desk@example.test","description":"Camera and audio equipment","tags":["media"]}
```

| Error | When |
|---|---|
| 400 | A field is missing or invalid, the ID is not a number, or the search tag is blank |
| 404 | No profile has that ID |
| 409 | Another profile already uses that email, ignoring case |

## DTO decisions

- Create, replace, patch and response each have their own DTO. Entities never appear in a response.
- PUT requires every editable field. An ID in a request body is ignored, so generated IDs never change.
- PATCH treats an explicit `null` the same as a missing field: the stored value is kept. Every field is required, so there is nothing to clear.
- `tags` may be an empty list. In PATCH, a supplied list replaces the whole set.
- Emails are stored in lower case. Tags keep their case, and search matches the complete tag ignoring case.
