# Technical design

## Stack

| Part | Choice | Why |
|---|---|---|
| Language | Java 17 target | Lowest version Spring Boot 4 supports, so it runs on any newer JDK |
| Framework | Spring Boot 4.2.1 (Web MVC, Data JPA, Validation) | Current stable release |
| Database | H2, stored in a file | Relational, survives restarts, nothing to install |
| Build | Maven Wrapper | No Maven installation needed |
| Tests | JUnit, AssertJ, `@DataJpaTest` | Queries run against a real database, not mocks |

There is no frontend, so there is no UI design document.

## Structure

```
edu.sst.campusequipmentlending
├── controller   HTTP only: routes, status codes, validation   (phases 2 and 3)
├── service      Rules, transactions, entity <-> DTO mapping    (phases 2 and 3)
├── dto          Request and response shapes                    (phases 2 and 3)
├── repository   Database queries
└── entity       Persisted records
```

A request flows controller → service → repository. Entities never leave the service layer.

## Database schema

```
lending_desk_profiles 1 ──── * equipment_items
         │ 1                          │ 1
         * lending_desk_profile_tags  * equipment_item_tags
```

| Table | Columns |
|---|---|
| `lending_desk_profiles` | `id` PK, `name`, `email` unique, `description` (1000) |
| `lending_desk_profile_tags` | `profile_id` FK, `tag`; PK is both columns |
| `equipment_items` | `id` PK, `name`, `description` (1000), `owner_id` FK → `lending_desk_profiles.id` |
| `equipment_item_tags` | `item_id` FK, `tag`; PK is both columns |

Every column is `NOT NULL`. Hibernate creates the tables (`ddl-auto=update`).

## Configuration

Defaults live in `application.properties`. Override them with `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`. Real passwords never go in the repository.

## Decisions

| # | Decision | Reason |
|---|---|---|
| D1 | The relationship field is called `owner` | `findByOwner_Id` then works as a derived query |
| D2 | Only the item points to the profile; the profile has no item list | Listings are fetched by query, so a second side would only need to be kept in sync |
| D3 | Emails are stored in lower case | The unique constraint then also rejects emails that differ only by case, even with simultaneous requests |
| D4 | "Categories" are stored as a set of text tags | The lab searches by tag; `Category` becomes its own record in the final project |
| D5 | Tags keep the case they were entered in; search ignores case | Display stays as typed |
| D6 | `open-in-view` is off | Lazy data must be loaded in the service, which stops entities leaking into controllers |
| D7 | *(phase 2)* An explicit `null` in PATCH means "not supplied", so the field is unchanged | Every field is required, so there is nothing to clear |
| D8 | *(phase 2)* Error statuses come from exceptions carrying their own status | A global error handler is outside this lab |
