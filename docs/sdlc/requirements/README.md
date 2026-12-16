# Product Requirements

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start narrative -->
## Summary

### REQ-TECH-STACK · approved · source: requirements:technology stack

Product owner approved a fixed technology stack; design and build must use exactly these choices, no substitutions.

- Backend: Spring Boot 4.1
- Cloud: AWS
- Database: PostgreSQL 16
- Frontend: Vue 3

### REQ-SCOPE · approved · source: requirements:delivery scope

Lightweight delivery scope (v1, approved). Covers account auth, shelf/book CRUD, data isolation, and shelf capacity; explicitly excludes password reset, email, payments, and file uploads.

In scope: email/password sign-up, sign-in/sign-out, sign-in page as the only screen for signed-out visitors, shelf create/rename/delete (cascading book delete), duplicate shelf-name rejection ('name is taken'), book add/view/mark-read/delete, newest-first book listing with title/author/read state, per-user data isolation ('not found' for others' data), configurable shelf capacity (MAX_BOOKS_PER_SHELF, default 50) with 'shelf is full' message, session-based login with bcrypt-hashed passwords, books default unread, book title/author immutable after creation, free app with no billing, no pagination.
Out of scope: password reset / forgot-password flow (no email sending), payments/billing, file uploads.

### REQ-FEAT-AUTH · approved · source: requirements:Sign-in & accounts

Account creation, sign-in and sign-out behavior for the app, including the restriction that signed-out visitors see only the sign-in page and that no account-recovery flow exists.

- Create an account: signed-out visitor signs up from the sign-in page with email + password (both required); duplicate email is rejected without creating a duplicate account; success signs the user in.
- Sign in: registered user signs in with email + password; correct credentials start a session and go to the shelves list; non-matching credentials show a sign-in failure.
- Sign out: signed-in user can sign out, ending the session and returning to the sign-in page.
- No account recovery option: no forgot-password/reset link is shown, consistent with excluding email sending.

### REQ-FEAT-SHELVES · approved · source: requirements:Managing shelves

Rules for creating, viewing, renaming, and deleting shelves, including per-user name uniqueness and cascading delete of a shelf's books.

- Create a shelf: name 1-100 characters; empty or over-long name rejected with reason; new shelf appears in the user's list.
- Reject duplicate shelf names: a user cannot have two shelves with the same name (rejected with 'name is taken'); uniqueness is per-user only, so another user may use the same name.
- View my shelves: user sees only their own shelves; empty list shown with option to create a shelf when they own none.
- Rename a shelf: new name must be 1-100 characters and not already used by another of the user's shelves; empty, over-long, or duplicate names are rejected.
- Delete a shelf and its books: deleting a shelf also deletes all of its books; other shelves/books are unaffected.

### REQ-FEAT-BOOKS · approved · source: requirements:Managing books

Rules for adding, viewing, toggling, and deleting books on a shelf, including the shelf capacity limit and the immutability of title/author after creation.

- Add a book: requires title and author (both required); defaults to unread.
- Reject adding to a full shelf: once a shelf reaches its capacity limit, additions are refused with a 'shelf is full' message.
- View a shelf's books: books shown newest-added first, each with title, author, and read/unread state; single list, no pagination; empty shelf offers option to add a book.
- Mark a book read or unread: toggle read state; updated state shown on the shelf.
- Delete a book: removed from the shelf and no longer appears in the list.
- Title and author fixed after creation: only the read state can change or the book can be deleted; no edit of title/author.

### REQ-FEAT-PRIVACY · approved · source: requirements:Privacy & access

Per-user data isolation and the app's free, no-billing model.

- Each person sees and changes only their own shelves and books; another person's shelf or book returns 'not found'.
- Free app with no billing: no payment, plan selection, or billing step is ever presented, including during account, shelf, or book creation.

### NFR-001 · approved · source: requirements:NFR-001

Passwords must be stored only in hashed (bcrypt) form, never as plain text.

[security] When a user signs up, their password is stored only in hashed form (bcrypt) and never kept or shown as plain text.

### NFR-002 · approved · source: requirements:NFR-002

Sign-in failures must not reveal which field (email or password) was wrong.

[security] When a sign-in attempt fails, the user is shown a single failure message that does not reveal whether the email or the password was incorrect.

### NFR-003 · approved · source: requirements:NFR-003

Sessions must end on sign-out or expiry, with subsequent access attempts redirected to sign-in.

[security] A signed-in session ends when the user signs out, and after signing out or once a session has expired any attempt to open a shelf or book page is refused and the user is sent back to the sign-in page.

### NFR-004 · approved · source: requirements:NFR-004

Data isolation: users can only view/change their own shelves and books; others' data returns 'not found'.

[privacy] A user can view and change only the shelves and books they own; any attempt to reach another user's shelf or book returns 'not found' and changes nothing.

### NFR-005 · approved · source: requirements:NFR-005

Signed-out visitors are confined to the sign-in and sign-up pages.

[security] A visitor who is not signed in can reach only the sign-in and sign-up pages; any other request is redirected to the sign-in page with no shelves or books shown.

### NFR-006 · approved · source: requirements:NFR-006

Shelf capacity is a configurable setting defaulting to 50 books, with a 'shelf is full' message when the limit is reached.

[maintainability] The maximum number of books a shelf can hold is a configurable setting (MAX_BOOKS_PER_SHELF), defaulting to 50; additions are rejected with a 'shelf is full' message once the configured limit is reached.
<!-- sdlc:auto:end narrative -->

<!-- sdlc:auto:start summary -->
**Requirements version:** v1  
**Delivery scope:** lightweight  
**Approved:** 2026-12-16

**Capabilities in scope:** Email and password sign-up, Sign in and sign out, Sign-in page as the only screen for signed-out visitors, Create a shelf with a name up to 100 characters, Reject duplicate shelf names per user with a "name is taken" message, Add a book with required title and author to a shelf, View your list of shelves, View a shelf's books newest-first showing title, author and read state, Mark a book read or unread, Delete a book, Rename a shelf, Delete a shelf, also deleting its books, Per-user data isolation — others' shelves and books return "not found", Shelf capacity limit (default 50) with a "shelf is full" message, Session-based login with hashed passwords (bcrypt), New books default to unread, Book title and author fixed after creation (only read state changes), No password-reset / forgot-password flow, Free app — no billing or payments, No pagination on shelf and book lists

**Approved technology stack:**

| Layer | Choice | Rationale |
|---|---|---|
| backend | Spring Boot | — |
| cloud | AWS | — |
| database | PostgreSQL | — |
| frontend | Vue | — |
<!-- sdlc:auto:end summary -->

<!-- sdlc:auto:start epics -->
## EPIC-001: Authentication and Access Control

Email and password based account creation and session management for a personal bookshelf app. Signed-out visitors can only reach the sign-in page. Sessions are session-based with hashed passwords (bcrypt). No external services are used and, because email is excluded, there is no password-reset / forgot-password flow.

### US-001: Sign up with email and password

**Priority:** critical

> As a new visitor, I want to create an account using my email address and a password, so that I can have my own private bookshelf.

| ID | Given | When | Then |
|---|---|---|---|
| AC-001 | I am a signed-out visitor on the sign-in page | I choose to sign up and submit a valid email address and a password | an account is created, my password is stored only in hashed form (bcrypt), and I am signed in |
| AC-002 | an account already exists for a given email address | I try to sign up again with that same email address | the sign-up is rejected and the account is not duplicated |
| AC-003 | I am on the sign-up form | I submit with the email or the password missing | the account is not created and I am told the missing field is required |

### US-002: Sign in to my account

**Priority:** critical

> As a registered user, I want to sign in with my email and password, so that I can access my own shelves and books.

| ID | Given | When | Then |
|---|---|---|---|
| AC-004 | I have a registered account | I submit my correct email and password on the sign-in page | a session is started and I reach my list of shelves |
| AC-005 | I am on the sign-in page | I submit an email and password that do not match a stored account | I am not signed in and I am shown a sign-in failure message that does not reveal which field was wrong |

### US-003: Sign out of my account

**Priority:** high

> As a signed-in user, I want to sign out, so that my session ends and no one else using the device can reach my data.

| ID | Given | When | Then |
|---|---|---|---|
| AC-006 | I am signed in with an active session | I sign out | my session is ended and I am returned to the sign-in page |
| AC-007 | I have just signed out | I try to open any shelf or book page | I am not granted access and I am shown the sign-in page instead |

### US-004: Signed-out visitors see only the sign-in page

**Priority:** critical

> As a signed-out visitor, I want to be limited to the sign-in page, so that no bookshelf data is exposed to anyone who is not signed in.

| ID | Given | When | Then |
|---|---|---|---|
| AC-008 | I am not signed in | I request any page other than sign-in or sign-up | I am redirected to the sign-in page and shown no shelves or books |
| AC-009 | my session has expired | I attempt an action on a shelf or book | the action is not performed and I am sent to the sign-in page |

### US-005: No password-reset flow

**Priority:** low

> As a product owner, I want the app to deliberately exclude any forgot-password or password-reset flow, so that scope stays within the agreed MVP that excludes email sending.

| ID | Given | When | Then |
|---|---|---|---|
| AC-010 | I am on the sign-in page | I look for account-recovery options | no forgot-password or password-reset link is offered, consistent with the assumption that email is excluded so password reset is out of scope |

## EPIC-002: Shelf Management

Signed-in users create, view, rename and delete shelves they own. A shelf name is at most 100 characters and must be unique per user; a duplicate name is rejected with a "name is taken" message. Deleting a shelf also deletes all of its books (cascade).

### US-006: Create a shelf

**Priority:** critical

> As a signed-in user, I want to create a shelf with a name of up to 100 characters, so that I can organise my books into collections.

| ID | Given | When | Then |
|---|---|---|---|
| AC-011 | I am signed in | I create a shelf with a name between 1 and 100 characters that I do not already use | the shelf is created and appears in my list of shelves |
| AC-012 | I am creating a shelf | I submit a name longer than 100 characters | the shelf is not created and I am told the name is too long |
| AC-013 | I am creating a shelf | I submit an empty name | the shelf is not created and I am told a name is required |

### US-007: Reject duplicate shelf names

**Priority:** high

> As a signed-in user, I want to be prevented from having two shelves with the same name, so that my shelf names stay unambiguous.

| ID | Given | When | Then |
|---|---|---|---|
| AC-014 | I already have a shelf with a given name | I try to create another shelf with that same name | the shelf is not created and I am shown a "name is taken" message |
| AC-015 | another user has a shelf with a given name | I create a shelf with that same name | my shelf is created, because uniqueness applies only within my own shelves |

### US-008: View my list of shelves

**Priority:** high

> As a signed-in user, I want to see the list of shelves I own, so that I can choose a shelf to work with.

| ID | Given | When | Then |
|---|---|---|---|
| AC-016 | I am signed in and own one or more shelves | I open my shelves list | I see all of my shelves and none belonging to any other user |
| AC-017 | I am signed in and own no shelves | I open my shelves list | I see an empty list with the option to create a shelf |

### US-009: Rename a shelf

**Priority:** medium

> As a signed-in user, I want to rename one of my shelves, so that I can correct or update its name.

| ID | Given | When | Then |
|---|---|---|---|
| AC-018 | I own a shelf | I rename it to a name between 1 and 100 characters that I do not already use for another shelf | the shelf's name is updated |
| AC-019 | I own a shelf and also have another shelf with a given name | I rename the first shelf to that given name | the rename is rejected and I am shown a "name is taken" message |
| AC-020 | I own a shelf | I rename it to an empty name or a name longer than 100 characters | the rename is rejected and I am told why |

### US-010: Delete a shelf and its books

**Priority:** medium

> As a signed-in user, I want to delete one of my shelves, so that I can remove a collection I no longer want.

| ID | Given | When | Then |
|---|---|---|---|
| AC-021 | I own a shelf that contains books | I delete the shelf | the shelf and all of its books are deleted and the shelf no longer appears in my list |
| AC-022 | I own a shelf | I delete it | my other shelves and their books are unaffected |

## EPIC-003: Book Management

Signed-in users add books (title and author both required) to their own shelves, view a shelf's books newest-first with title, author and read state, toggle a book read/unread, and delete a book. New books default to unread. A book's title and author are fixed after creation; only the read state can change. A shelf holds at most MAX_BOOKS_PER_SHELF books (configurable, default 50) and adding to a full shelf is rejected with a "shelf is full" message. Lists are not paginated given the per-shelf cap.

### US-011: Add a book to a shelf

**Priority:** critical

> As a signed-in user, I want to add a book with a title and an author to one of my shelves, so that I can record the books in my collection.

| ID | Given | When | Then |
|---|---|---|---|
| AC-023 | I own a shelf that is below its capacity | I add a book with both a title and an author provided | the book is added to that shelf and defaults to unread |
| AC-024 | I am adding a book | I submit with the title or the author missing | the book is not added and I am told the missing field is required |

### US-012: Reject adding to a full shelf

**Priority:** high

> As a signed-in user, I want to be prevented from adding a book to a shelf that is already full, so that the per-shelf capacity limit is enforced.

| ID | Given | When | Then |
|---|---|---|---|
| AC-025 | one of my shelves already holds MAX_BOOKS_PER_SHELF books (default 50) | I try to add another book to it | the book is not added and I am shown a "shelf is full" message |
| AC-026 | MAX_BOOKS_PER_SHELF is configured to a value other than the default of 50 | a shelf reaches that configured limit | further additions to that shelf are rejected with a "shelf is full" message at the configured limit |

### US-013: View a shelf's books newest-first

**Priority:** high

> As a signed-in user, I want to see the books on a shelf ordered newest-first with title, author and read state, so that I can review what is on that shelf.

| ID | Given | When | Then |
|---|---|---|---|
| AC-027 | I own a shelf with several books | I open that shelf | I see its books ordered newest-added first, each showing title, author and whether it is read or unread |
| AC-028 | I own a shelf with no books | I open that shelf | I see an empty book list with the option to add a book |
| AC-029 | I open a shelf of any permitted size up to MAX_BOOKS_PER_SHELF | the book list is displayed | all books are shown on a single list without pagination, consistent with the per-shelf cap |

### US-014: Mark a book read or unread

**Priority:** medium

> As a signed-in user, I want to toggle a book between read and unread, so that I can track my reading progress.

| ID | Given | When | Then |
|---|---|---|---|
| AC-030 | I own a book that is currently unread | I mark it as read | its read state becomes read and the change is shown on the shelf |
| AC-031 | I own a book that is currently read | I mark it as unread | its read state becomes unread and the change is shown on the shelf |

### US-015: Delete a book

**Priority:** medium

> As a signed-in user, I want to delete a book from one of my shelves, so that I can remove books I no longer want to track.

| ID | Given | When | Then |
|---|---|---|---|
| AC-032 | I own a book on one of my shelves | I delete it | the book is removed from the shelf and no longer appears in the list |

### US-016: Book title and author fixed after creation

**Priority:** low

> As a signed-in user, I want a book's title and author to stay fixed once the book is created, so that the app matches the agreed scope where only read state changes.

| ID | Given | When | Then |
|---|---|---|---|
| AC-033 | I own a book | I view it | I can change only its read/unread state or delete it, with no option to edit its title or author, consistent with the assumption that title and author are not editable after creation |

## EPIC-004: Per-User Data Isolation and Scope Boundaries

Each user can see and change only their own shelves and books; another user's shelf or book returns "not found" rather than a forbidden error. The app is entirely free with no billing or payments, and there is no email sending or file upload. All data is stored in PostgreSQL.

### US-017: Isolate each user's data

**Priority:** critical

> As a signed-in user, I want my shelves and books to be visible and changeable only by me, so that my collection stays private from other users.

| ID | Given | When | Then |
|---|---|---|---|
| AC-034 | another user owns a shelf | I try to view, rename, delete, or add a book to that shelf | the request returns "not found" and nothing is changed |
| AC-035 | another user owns a book | I try to view, toggle, or delete that book | the request returns "not found" and nothing is changed |
| AC-036 | I am signed in | I view my shelves and books | I see only data belonging to my own account |

### US-018: Free app with no billing or payments

**Priority:** low

> As a user, I want to use the whole app for free, so that I never encounter payment or billing steps.

| ID | Given | When | Then |
|---|---|---|---|
| AC-037 | I am using any part of the app | I create accounts, shelves, or books | no payment, plan selection, or billing step is ever presented, consistent with the assumption that the app is entirely free |
<!-- sdlc:auto:end epics -->
