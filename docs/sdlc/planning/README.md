# Planning

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start narrative -->
### EPIC-001 · approved · source: planning:EPIC-001

Email/password account creation and session management for the bookshelf app. Signed-out visitors can only reach the sign-in page; sessions use hashed (bcrypt) passwords; no password-reset flow since email is out of scope.

Goal: provide authentication and access control so each person has a private, session-protected bookshelf, without any external email dependency.

**Related:** US-001, US-002, US-003, US-004, US-005

### EPIC-002 · approved · source: planning:EPIC-002

Signed-in users create, view, rename, and delete shelves they own, with per-user unique names (max 100 characters) and cascading deletion of a shelf's books.

Goal: let users organise their books into named collections they fully control, with duplicate-name protection scoped to each user.

**Related:** US-006, US-007, US-008, US-009, US-010

### EPIC-003 · approved · source: planning:EPIC-003

Signed-in users add books (title and author required) to their shelves, view them newest-first with read state, toggle read/unread, and delete books; shelves are capped at MAX_BOOKS_PER_SHELF (default 50).

Goal: let users track books per shelf with minimal fields and a simple read/unread status, enforcing a per-shelf capacity limit and immutable title/author after creation.

**Related:** US-011, US-012, US-013, US-014, US-015, US-016

### EPIC-004 · approved · source: planning:EPIC-004

Each user's shelves and books are visible and changeable only by that user, with other users' data returning 'not found'. The app is entirely free with no billing, email sending, or file upload; all data lives in PostgreSQL.

Goal: guarantee strict per-user data isolation and confirm the app's scope boundaries (no billing, no email, no uploads).

**Related:** US-017, US-018
<!-- sdlc:auto:end narrative -->
