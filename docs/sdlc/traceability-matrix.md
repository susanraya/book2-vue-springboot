# Traceability Matrix

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start legend -->
Built from recorded links, not written by a model: requirement key → plan item (`source_stable_key`) → development ticket (`stable_key`) → the ticket's test steps → the last live deployment that started after the work finished. **AC tests** counts the story's acceptance criteria that have a test case, and those whose test cases all passed in the latest finished E2E run. **Tests** counts the tests written for the story, and **Result** how many last passed, how many failed and when, as of this page's generation; the Documentation tab shows them live.
<!-- sdlc:auto:end legend -->

<!-- sdlc:auto:start matrix -->
| Requirement | Epic | Title | Plan items | Sprint | Design | Code | Commits | Ticket | Test step | Tests | Result | AC tests | Deployed |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| US-001 | EPIC-001 | Sign up with email and password | US-001 | 1 | POST /api/auth/signup, backend, database, frontend, users | backend/src/main/java/app/api/ApiController.java, backend/src/main/java/app/api/ApiError.java, backend/src/main/java/app/api/ApiException.java, backend/src/main/java/app/api/ErrorCode.java, backend/src/main/java/app/api/GlobalExceptionHandler.java +20 more | 399c4cd | delivered | succeeded | 0 | No tests | 0/3 tested · 0/3 passing | 07e1faa990a7 |
| US-002 | EPIC-001 | Sign in to my account | US-002 | 1 | POST /api/auth/login, backend, database, frontend, sessions, users | backend/src/main/java/app/api/ApiController.java, backend/src/main/java/app/api/ErrorCode.java, backend/src/main/java/app/auth/AuthController.java, backend/src/main/java/app/auth/AuthService.java, backend/src/main/java/app/auth/LoginRequest.java +8 more | 4f9c5e4 | delivered | succeeded | 0 | No tests | 0/2 tested · 0/2 passing | 07e1faa990a7 |
| US-003 | EPIC-001 | Sign out of my account | US-003 | 1 | POST /api/auth/logout, backend, frontend, sessions | backend/src/main/java/app/api/ApiController.java, backend/src/main/java/app/api/LogoutResponse.java, backend/src/test/java/app/api/ApiControllerTest.java, backend/src/test/java/app/integration/Us003LogoutIT.java, backend/src/test/java/app/security/SessionAuthenticationFilterTest.java +6 more | 73194e6 | delivered | succeeded | 0 | No tests | 0/2 tested · 0/2 passing | 07e1faa990a7 |
| US-004 | EPIC-001 | Signed-out visitors see only the sign-in page | US-004 | 1 | GET /api/me, backend, frontend, sessions | backend/src/main/java/app/api/ApiController.java, backend/src/main/java/app/api/ErrorCode.java, backend/src/main/java/app/api/MeResponse.java, backend/src/main/java/app/security/ApiAuthenticationEntryPoint.java, backend/src/main/java/app/security/SecurityConfig.java +8 more | 5b0dcd5 | delivered | succeeded | 0 | No tests | 0/2 tested · 0/2 passing | 07e1faa990a7 |
| US-005 | EPIC-001 | No password-reset flow | US-005 | 4 | frontend | — | — | not started | not run | 0 | No tests | 0/1 tested · 0/1 passing | — |
| US-006 | EPIC-002 | Create a shelf | US-006 | 2 | POST /api/shelves, backend, database, frontend, shelves | — | — | not started | not run | 0 | No tests | 0/3 tested · 0/3 passing | — |
| US-007 | EPIC-002 | Reject duplicate shelf names | US-007 | 2 | POST /api/shelves, backend, database, shelves | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-008 | EPIC-002 | View my list of shelves | US-008 | 2 | GET /api/shelves, backend, frontend, shelves | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-009 | EPIC-002 | Rename a shelf | US-009 | 2 | PATCH /api/shelves/{shelfId}, backend, database, frontend, shelves | — | — | not started | not run | 0 | No tests | 0/3 tested · 0/3 passing | — |
| US-010 | EPIC-002 | Delete a shelf and its books | US-010 | 2 | DELETE /api/shelves/{shelfId}, backend, books, database, frontend, shelves | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-011 | EPIC-003 | Add a book to a shelf | US-011 | 3 | POST /api/shelves/{shelfId}/books, backend, books, database, frontend, shelves | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-012 | EPIC-003 | Reject adding to a full shelf | US-012 | 3 | POST /api/shelves/{shelfId}/books, backend, books, shelves | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-013 | EPIC-003 | View a shelf's books newest-first | US-013 | 3 | GET /api/shelves/{shelfId}/books, backend, books, frontend | — | — | not started | not run | 0 | No tests | 0/3 tested · 0/3 passing | — |
| US-014 | EPIC-003 | Mark a book read or unread | US-014 | 3 | PATCH /api/books/{bookId}, backend, books, frontend | — | — | not started | not run | 0 | No tests | 0/2 tested · 0/2 passing | — |
| US-015 | EPIC-003 | Delete a book | US-015 | 3 | DELETE /api/books/{bookId}, backend, books, frontend | — | — | not started | not run | 0 | No tests | 0/1 tested · 0/1 passing | — |
| US-016 | EPIC-003 | Book title and author fixed after creation | US-016 | 4 | PATCH /api/books/{bookId}, backend, books, frontend | — | — | not started | not run | 0 | No tests | 0/1 tested · 0/1 passing | — |
| US-017 | EPIC-004 | Isolate each user's data | US-017, US-017-T1, US-017-T2, US-017-T3 | 4 | DELETE /api/books/{bookId}, DELETE /api/shelves/{shelfId}, GET /api/shelves, GET /api/shelves/{shelfId}/books, PATCH /api/books/{bookId}, PATCH /api/shelves/{shelfId}, POST /api/shelves/{shelfId}/books, backend, books, database, shelves, users | — | — | not started | not run | 0 | No tests | 0/3 tested · 0/3 passing | — |
| US-018 | EPIC-004 | Free app with no billing or payments | US-018 | 4 | frontend | — | — | not started | not run | 0 | No tests | 0/1 tested · 0/1 passing | — |
<!-- sdlc:auto:end matrix -->
