# Campus Equipment Lending

A Spring Boot API for campus lending desks and the equipment each desk manages.

It has two modules: **profiles** (the desks) and **listings** (individual equipment units, each owned by one desk).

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

The tables are created automatically. The settings are in `src/main/resources/application.properties`.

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

## Listings API

A listing is one physical equipment unit. `ownerId` is the ID of the desk that manages it.

| Method | Path | Purpose | Success |
|---|---|---|---|
| POST | `/api/listings` | Create a listing | 201 |
| GET | `/api/listings` | List all equipment | 200 |
| GET | `/api/listings/{id}` | Get one listing | 200 |
| PUT | `/api/listings/{id}` | Replace all editable fields | 200 |
| PATCH | `/api/listings/{id}` | Change only the supplied fields | 200 |
| GET | `/api/listings/search?tag=camera` | Find listings by tag | 200 |
| GET | `/api/listings/by-owner/{ownerId}` | List one desk's equipment | 200 |

```bash
curl -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{"name":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}'
```

```json
{"id":1,"name":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}
```

| Error | When |
|---|---|
| 400 | A field is missing or invalid, an ID is not a number, or the search tag is blank |
| 404 | No listing has that ID, or no profile matches the owner ID |

A desk without equipment returns `[]`. A desk that does not exist returns 404.

## DTO decisions

- Create, replace, patch and response each have their own DTO. Entities never appear in a response.
- PUT requires every editable field. An ID in a request body is ignored, so generated IDs never change.
- PATCH treats an explicit `null` the same as a missing field: the stored value is kept. Every field is required, so there is nothing to clear.
- Listings refer to their desk by `ownerId` in requests and responses. PUT and PATCH can move a listing to another desk.
- `tags` may be an empty list. In PATCH, a supplied list replaces the whole set.
- Emails are stored in lower case. Tags keep their case, and search matches the complete tag ignoring case.

## Verification

Automated: `./mvnw test` runs 64 tests, all passing.

Over HTTP: the Postman collection in [`postman/`](postman/Campus-Equipment-Lending.postman_collection.json) sends 39 requests, all passing.

1. Start the application with an empty database (see [Database](#database)). The sample emails must not exist yet.
2. In Postman, import the collection and run it.
3. Restart the application, then run only the folder **5. After a restart**.

| Check | Result |
|---|---|
| Create, list, get, replace, patch and search, both modules | 201 for create, 200 for the rest |
| Responses contain only DTO fields | Confirmed |
| Records survive a restart | Desk and camera still present and still linked |
| PATCH one field | Other fields unchanged |
| PATCH with explicit `null` | Nothing changes |
| Mixed-case tag search | Record found once |
| Search without matches | `[]` |
| Invalid input | 400 |
| Missing record | 404 |
| Duplicate email, also in different case | 409 |
| 10 simultaneous creates with one email | One 201, nine 409 |
| Listings of an existing owner | That owner's listings, or `[]` if there are none |
| Listings of an unknown owner | 404 |
