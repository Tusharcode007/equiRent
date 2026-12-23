# Changelog

## Phase 1: Foundation and persistence (2026-12-23)

- Set up Campus Equipment Lending on Spring Boot 4.2.1 with a file-based H2 database.
- Added the `LendingDeskProfile` and `EquipmentItem` entities. Each item belongs to one desk.
- Added both repositories with email, tag and owner queries.
- Added 11 tests, including one that restarts the application and reads the same records back.
- Wrote the requirements, technical design, plan and traceability documents.
