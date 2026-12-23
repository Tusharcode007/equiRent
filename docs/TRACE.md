# Traceability

Shows where each requirement from [REQUIREMENTS.md](REQUIREMENTS.md) is implemented and what proves it works. A requirement is marked Done only when its check has passed.

**Progress:** phase 1 of 4 complete.

| ID | Requirement | Phase | Code | Check | Status |
|---|---|---|---|---|---|
| F1 | Application, package, entry point | 1 | `CampusEquipmentLendingApplication` | `contextLoads` | Done |
| F2 | Relational database, survives restart | 1 | `application.properties` | `recordsAndTheirRelationshipSurviveARestart` | Done |
| F3 | Profile record | 1 | `LendingDeskProfile` | `savingGeneratesAnId` | Done |
| F4 | Unique contact email | 1 | `LendingDeskProfile.setEmail`, unique column | `databaseRejectsEmailsThatDifferOnlyByCase` | Done |
| F5 | Equipment record | 1 | `EquipmentItem` | `recordsAndTheirRelationshipSurviveARestart` | Done |
| F6 | One profile, many listings, owner required | 1 | `EquipmentItem.owner` | `oneProfileCanOwnSeveralItems`, `itemWithoutAnOwnerIsRejected` | Done |
| R1 | `findByEmailIgnoreCase` | 1 | `LendingDeskProfileRepository` | `findsEmailIgnoringCase` | Done |
| R2 | Profile `findDistinctByTag` | 1 | `LendingDeskProfileRepository` | `tagSearchIgnoresCaseAndReturnsEachProfileOnce` | Done |
| R3 | Item `findDistinctByTag` | 1 | `EquipmentItemRepository` | `tagSearchIgnoresCaseAndReturnsEachItemOnce` | Done |
| R4 | `findByOwner_Id` | 1 | `EquipmentItemRepository` | `oneProfileCanOwnSeveralItems`, `ownerWithoutItemsHasAnEmptyList` | Done |
| R5 | Bound parameters, complete tag, no duplicates | 1 | Both repositories | `tagSearchMatchesOnlyCompleteTags` and the two tag tests above | Done |
| P1–P6 | Profiles API | 2 | | | Planned |
| L1–L7 | Listings API | 3 | | | Planned |
| A1–A8 | Rules for both APIs | 2, 3 | | | Planned |
| S1 | README | 4 | `README.md` | | Started |
| S2 | Postman collection | 4 | | | Planned |
| S3 | Instructor access | 4 | | | Planned |
| S4 | Submission form | 4 | | | Planned |
