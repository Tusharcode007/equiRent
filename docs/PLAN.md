# Implementation plan

One phase at a time. Each phase is reviewed before the next one starts.

## Phase 1: Foundation and persistence (complete)

- [x] Project setup, database configuration, documentation
- [x] `LendingDeskProfile` and `EquipmentItem` entities
- [x] Both repositories with the required methods

**Done when:** the application starts, every repository method is tested against a real database, and records survive a restart.
**Covers:** F1–F6, R1–R5

## Phase 2: Profiles API

- [ ] Four `LendingDeskProfile` DTOs with validation
- [ ] `LendingDeskProfileService`
- [ ] `LendingDeskProfileController`

**Done when:** all six endpoints work over HTTP, including 400, 404 and 409, and patching one field preserves the rest.
**Covers:** P1–P6, and A1–A8 for profiles. **Needs:** phase 1

## Phase 3: Listings API

- [ ] Four `EquipmentItem` DTOs with validation
- [ ] `EquipmentItemService`, including the owner check
- [ ] `EquipmentItemController`

**Done when:** all seven endpoints work over HTTP, and an unknown owner returns 404 while an owner without listings returns `[]`.
**Covers:** L1–L7, and A1–A5, A7, A8 for listings. **Needs:** phase 2

## Phase 4: Verify and submit

- [ ] Postman collection covering the lab's sample walkthrough and every error case
- [ ] Full run against the packaged application, including a restart
- [ ] README completed with endpoint examples and verification results
- [ ] Submission form (done by the student)

**Done when:** a fresh clone can be set up and checked using only the README.
**Covers:** S1–S4. **Needs:** phase 3

## Later labs

Consistent API errors, JWT and roles, loan workflow with atomic approval, notifications, Docker and CI. See the end of [REQUIREMENTS.md](REQUIREMENTS.md).
