# Requirements

What we are building, for whom, and what is in or out of scope. Requirement IDs are used in [TRACE.md](TRACE.md).

## Product

**Campus Equipment Lending** is one place for a campus to list the equipment its lending desks manage, review loan requests, and record who has each item.

| User | Needs |
|---|---|
| Student | Find equipment, request it for a date range, see their own requests and decisions |
| Staff | Manage inventory, decide on requests, record pickups and returns |

## Lab 02 scope (current submission)

A directory of lending desks and the individual equipment units each desk manages, exposed as a DTO-based REST API.

### Foundation and persistence

| ID | Requirement |
|---|---|
| F1 | Application named Campus Equipment Lending, base package `edu.sst.campusequipmentlending`, entry point `CampusEquipmentLendingApplication` |
| F2 | Connected to a relational database; records survive a restart |
| F3 | `LendingDeskProfile`: generated ID, name, contact email, summary, supported categories |
| F4 | Contact emails are unique |
| F5 | `EquipmentItem`: generated ID, name, description, categories, owning desk |
| F6 | A profile can own many listings; each listing refers to an existing profile, persisted through JPA |
| R1 | `LendingDeskProfileRepository.findByEmailIgnoreCase` |
| R2 | `LendingDeskProfileRepository.findDistinctByTag` |
| R3 | `EquipmentItemRepository.findDistinctByTag` |
| R4 | `EquipmentItemRepository.findByOwner_Id` |
| R5 | Tag queries use bound parameters, match the complete tag ignoring case, and return each record once |

### Profiles API (`/api/profiles`)

| ID | Endpoint | Method name | Success |
|---|---|---|---|
| P1 | `POST /api/profiles` | `create` | 201 |
| P2 | `GET /api/profiles` | `findAll` | 200 |
| P3 | `GET /api/profiles/{id}` | `findById` | 200 |
| P4 | `PUT /api/profiles/{id}` | `replace` | 200 |
| P5 | `PATCH /api/profiles/{id}` | `patch` | 200 |
| P6 | `GET /api/profiles/search` | `searchByTag` | 200 |

### Listings API (`/api/listings`)

| ID | Endpoint | Method name | Success |
|---|---|---|---|
| L1 | `POST /api/listings` | `create` | 201 |
| L2 | `GET /api/listings` | `findAll` | 200 |
| L3 | `GET /api/listings/{id}` | `findById` | 200 |
| L4 | `PUT /api/listings/{id}` | `replace` | 200 |
| L5 | `PATCH /api/listings/{id}` | `patch` | 200 |
| L6 | `GET /api/listings/search` | `searchByTag` | 200 |
| L7 | `GET /api/listings/by-owner/{ownerId}` | `findByOwnerId` | 200 |

### Rules for both APIs

| ID | Requirement |
|---|---|
| A1 | Separate Create, Replace, Patch and Response DTOs per resource; controllers never expose entities |
| A2 | Controllers delegate to the service method of the same name; services do the mapping |
| A3 | A list or search with no matches returns an empty array |
| A4 | 400 for invalid input |
| A5 | 404 for a missing record or owner, including owner lookup |
| A6 | 409 for a conflicting contact email |
| A7 | PUT supplies the full editable state; PATCH changes only supplied fields; IDs never change |
| A8 | Handling of an explicit `null` in PATCH is documented |

### Submission

| ID | Requirement |
|---|---|
| S1 | README: setup, database instructions, endpoint examples, DTO decisions, verification results |
| S2 | Postman collection or equivalent request checklist |
| S3 | Instructor can access the repository |
| S4 | Form submitted with name, SST email, roll number, repository URL and full commit hash |

**Out of scope for Lab 02:** loan requests, availability by date, staff decisions, pickups, returns, authentication, pagination, and a global error handler.

## Later: final project

Kept here so Lab 02 decisions do not block it.

- `Category` as its own record, and a unique asset tag per item. Retired items stay in history but take no new requests.
- Loan workflow: Pending → Approved, Declined or Cancelled; Approved → Checked Out or Cancelled; Checked Out → Returned.
- Date ranges are inclusive. Pending requests do not reserve anything. Approval checks overlaps and reserves **atomically**: of two competing approvals, exactly one succeeds and the other gets a conflict.
- JWT authentication, role permissions, and resource ownership.
- In-app notification for each approval or decline.
- Integration tests, Docker packaging, tests in CI.
