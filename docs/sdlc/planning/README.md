# Planning

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start narrative -->
### EPIC-001 · approved · source: planning:EPIC-001

Covers email/password account creation and session-based sign-in/sign-out, with signed-out visitors restricted to the sign-in page. Explicitly excludes any password-reset flow since email sending is out of scope.

Email and password based account creation and session management for a personal bookshelf app. Signed-out visitors can only reach the sign-in page. Sessions are session-based with hashed passwords (bcrypt). No external services are used and, because email is excluded, there is no password-reset / forgot-password flow.

**Related:** US-001, US-002, US-003, US-004, US-005

### EPIC-002 · approved · source: planning:EPIC-002

Covers creating, viewing, renaming and deleting shelves owned by a signed-in user, with per-user name uniqueness (max 100 chars) and cascade delete of a shelf's books.

Signed-in users create, view, rename and delete shelves they own. A shelf name is at most 100 characters and must be unique per user; a duplicate name is rejected with a "name is taken" message. Deleting a shelf also deletes all of its books (cascade).

**Related:** US-006, US-007, US-008, US-009, US-010

### EPIC-003 · approved · source: planning:EPIC-003

Covers adding books (title and author required) to a shelf, viewing a shelf's books newest-first with read state, toggling read/unread, and deleting books, bounded by a per-shelf capacity setting.

Signed-in users add books (title and author both required) to their own shelves, view a shelf's books newest-first with title, author and read state, toggle a book read/unread, and delete a book. New books default to unread. A book's title and author are fixed after creation; only the read state can change. A shelf holds at most MAX_BOOKS_PER_SHELF books (configurable, default 50) and adding to a full shelf is rejected with a "shelf is full" message. Lists are not paginated given the per-shelf cap.

**Related:** US-011, US-012, US-013, US-014, US-015, US-016

### EPIC-004 · approved · source: planning:EPIC-004

Covers strict per-user data isolation (other users' shelves/books return not-found) and confirms the app has no billing, email, or file-upload functionality, with all data in PostgreSQL.

Each user can see and change only their own shelves and books; another user's shelf or book returns "not found" rather than a forbidden error. The app is entirely free with no billing or payments, and there is no email sending or file upload. All data is stored in PostgreSQL.

**Related:** US-017, US-018

### PLAN-SPRINT-1 · approved · source: planning:Sprint 1

Sprint 1 targets EPIC-001 (Authentication and Access Control), capacity 30 points, covering sign-up, sign-in, sign-out, sign-out-page restriction, and the deliberate absence of password reset.

Plan v1, approved. Goal: EPIC-001 Authentication and Access Control. Capacity: 30. Items: EPIC-001 [epic, unassigned]; US-001 Sign up with email and password (5 pts, backend-agent); US-002 Sign in to my account (5 pts, backend-agent); US-003 Sign out of my account (2 pts, backend-agent); US-004 Signed-out visitors see only the sign-in page (3 pts, frontend-agent); US-005 No password-reset flow (1 pt, qa-agent). Estimated total: 16 of 30 points.

**Related:** EPIC-001, US-001, US-002, US-003, US-004, US-005

### PLAN-SPRINT-2 · approved · source: planning:Sprint 2

Sprint 2 targets EPIC-002 (Shelf Management), capacity 30 points, covering shelf create/rename/delete, duplicate-name rejection, and the shelves list view.

Plan v1, approved. Goal: EPIC-002 Shelf Management. Capacity: 30. Items: EPIC-002 [epic, unassigned]; US-006 Create a shelf (3 pts, backend-agent); US-007 Reject duplicate shelf names (2 pts, backend-agent); US-008 View my list of shelves (2 pts, frontend-agent); US-009 Rename a shelf (3 pts, backend-agent); US-010 Delete a shelf and its books (3 pts, backend-agent). Estimated total: 13 of 30 points.

**Related:** EPIC-002, US-006, US-007, US-008, US-009, US-010

### PLAN-SPRINT-3 · approved · source: planning:Sprint 3

Sprint 3 targets EPIC-003 (Book Management), capacity 30 points, covering adding books, capacity enforcement, the newest-first book list, read/unread toggling, deletion, and immutability of title/author.

Plan v1, approved. Goal: EPIC-003 Book Management. Capacity: 30. Items: EPIC-003 [epic, unassigned]; US-011 Add a book to a shelf (3 pts, backend-agent); US-012 Reject adding to a full shelf (2 pts, backend-agent); US-013 View a shelf's books newest-first (3 pts, frontend-agent); US-014 Mark a book read or unread (2 pts, backend-agent); US-015 Delete a book (2 pts, backend-agent); US-016 Book title and author fixed after creation (1 pt, qa-agent). Estimated total: 13 of 30 points.

**Related:** EPIC-003, US-011, US-012, US-013, US-014, US-015, US-016

### PLAN-SPRINT-4 · approved · source: planning:Sprint 4

Sprint 4 targets non-functional requirements and validation, capacity 30 points, covering per-user data isolation (ownership checks and a cross-user isolation test suite) and confirming the app remains free of billing.

Plan v1, approved. Goal: Non-functional requirements and validation. Capacity: 30. Items: EPIC-004 [epic, unassigned]; US-017 Isolate each user's data (8 pts, security-agent) with subtasks US-017-T1 Add ownership checks to shelf endpoints (backend-agent), US-017-T2 Add ownership checks to book endpoints (backend-agent), US-017-T3 Add cross-user isolation test suite (qa-agent); US-018 Free app with no billing or payments (1 pt, qa-agent). Estimated total: 9 of 30 points (task items are unestimated). Item-to-sprint grouping here follows the sprint's stated goal and each item's parent epic, since the plan input did not list items under per-sprint headers explicitly.

**Related:** EPIC-004, US-017, US-017-T1, US-017-T2, US-017-T3, US-018
<!-- sdlc:auto:end narrative -->
