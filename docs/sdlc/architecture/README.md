# Architecture

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start narrative -->
## Overview

### ARCH-COMP-FRONTEND · approved · source: architecture:components:frontend

Vue 3 single-page app serving sign-in/sign-up and the shelves/books screens.

Component: Bookshelf SPA (Vue 3). Stores the opaque session token client-side, sends it as Authorization: Bearer on every API call, and uses route guards to keep signed-out visitors on the sign-in page.

**Related:** ARCH-TECH-FRONTEND, ARCH-API-SURFACE

### ARCH-COMP-BACKEND · approved · source: architecture:components:backend

Spring Boot 4.1 REST API handling auth, session validation, and shelf/book CRUD with per-user isolation.

Component: Bookshelf API (Spring Boot 4.1). Responsibilities: sign-up/sign-in/sign-out, opaque token session validation, shelf and book CRUD, per-user data isolation, duplicate shelf-name and capacity enforcement, and bcrypt password hashing.

**Related:** ARCH-TECH-BACKEND, ARCH-API-SURFACE, ARCH-DATA-MODEL

### ARCH-COMP-DB · approved · source: architecture:components:database

PostgreSQL 16 is the single source of truth for all app data.

Component: PostgreSQL Database (PostgreSQL 16). Stores users, sessions, shelves and books with per-user uniqueness constraints (shelf name scoped to owner) and cascade deletes from shelves to books.

**Related:** ARCH-TECH-DATABASE, ARCH-DATA-MODEL

### ARCH-FLOW-SIGNUP · approved · source: architecture:critical_paths:Sign up and auto sign-in

Sign-up validates and hashes credentials, creates the user, and immediately opens a session.

A visitor submits email and password. The API validates both are present, rejects a duplicate email, bcrypt-hashes the password, creates the user record, opens a session, and returns an opaque token in the response body, which the SPA stores for subsequent requests.

**Related:** ARCH-COMP-BACKEND, ARCH-DATA-MODEL

### ARCH-FLOW-ADDBOOK · approved · source: architecture:critical_paths:Add a book with capacity and ownership checks

Adding a book enforces session resolution, shelf ownership, capacity, and required fields before inserting as unread.

An authenticated user adds a book to a shelf they own. The API resolves the session token, confirms the shelf belongs to the user (otherwise not found), checks the shelf is below MAX_BOOKS_PER_SHELF, validates title and author are present, then inserts the book with is_read defaulted to false.

**Related:** ARCH-COMP-BACKEND, ARCH-DATA-MODEL

### ARCH-FLOW-SHELFNAME · approved · source: architecture:critical_paths:Create or rename a shelf with per-user unique name

Shelf create/rename validates name length and relies on a per-user unique constraint mapped to a friendly conflict message.

An authenticated user creates or renames a shelf. The API validates name length is 1-100 characters and relies on a per-user unique database constraint; a constraint violation is mapped to a 'name is taken' response. Uniqueness is scoped to the owner only, so two different users may have shelves with the same name.

**Related:** ARCH-COMP-BACKEND, ARCH-DATA-MODEL

### ARCH-DATA-MODEL · approved · source: architecture:entities

Four entities -- users, sessions, shelves, books -- support auth, per-user ownership, and cascade deletion.

users(id, email, password_hash, created_at); sessions(token, user_id, created_at, expires_at); shelves(id, user_id, name, created_at); books(id, shelf_id, title, author, is_read, created_at). Per-user unique constraint on shelf name; ON DELETE CASCADE from shelves to books.

**Related:** ARCH-COMP-DB

### ARCH-API-SURFACE · approved · source: architecture:endpoints

Eleven REST endpoints cover auth, shelves, and books, all scoped to the signed-in user.

Auth: POST /api/auth/signup (create account, email+password required and unique, starts session); POST /api/auth/login (returns opaque token; generic failure message, no field disclosure); POST /api/auth/logout (revokes token server-side); GET /api/me (signed-in user, used by SPA route guard). Shelves: GET /api/shelves (own shelves only); POST /api/shelves (create, name 1-100 chars, unique per user); PATCH /api/shelves/{shelfId} (rename, same validation/uniqueness); DELETE /api/shelves/{shelfId} (delete shelf and cascade its books). Books: GET /api/shelves/{shelfId}/books (newest-first, no pagination; title, author, read state); POST /api/shelves/{shelfId}/books (add book, title+author required, below-capacity, defaults unread); PATCH /api/books/{bookId} (toggle read state; title/author not editable); DELETE /api/books/{bookId} (delete a book the user owns).

**Related:** ARCH-COMP-FRONTEND, ARCH-COMP-BACKEND, ARCH-FLOW-SIGNUP, ARCH-FLOW-ADDBOOK, ARCH-FLOW-SHELFNAME

### ARCH-DEPLOY-TOPOLOGY · approved · source: architecture:deployment_nodes

Three deployment nodes on AWS: static SPA hosting, a containerized API service, and managed PostgreSQL.

SPA Host: Vue 3 static build served from S3 + CloudFront (static assets). API Service: Spring Boot 4.1 API running in a JVM 21 container on AWS (ECS/App Runner). Database: PostgreSQL 16 on Amazon RDS for PostgreSQL 16.

**Related:** ARCH-TECH-CLOUD

### ARCH-TECH-FRONTEND · approved · source: architecture:technology_decisions:Frontend

Vue 3 chosen as the approved frontend stack over React and Svelte.

Built as a Vue 3 SPA with vue-router guards that keep signed-out visitors on sign-in/sign-up and attach the stored Bearer token to API calls. Alternatives considered: React, Svelte.

**Related:** ARCH-COMP-FRONTEND

### ARCH-TECH-BACKEND · approved · source: architecture:technology_decisions:Backend

Spring Boot 4.1 chosen as the approved backend stack over Quarkus and Micronaut.

Hosts the REST API, bcrypt hashing via Spring Security crypto, an auth filter that resolves opaque session tokens, and JPA repositories enforcing per-user queries. Alternatives considered: Quarkus, Micronaut.

**Related:** ARCH-COMP-BACKEND

### ARCH-TECH-DATABASE · approved · source: architecture:technology_decisions:Database

PostgreSQL 16 chosen as the approved database over MySQL and SQLite.

Holds users, sessions, shelves and books with a per-user unique index on shelf names and ON DELETE CASCADE from shelves to books. Alternatives considered: MySQL, SQLite.

**Related:** ARCH-COMP-DB, ARCH-DATA-MODEL

### ARCH-TECH-CLOUD · approved · source: architecture:technology_decisions:Cloud

AWS chosen as the approved cloud provider over GCP and Azure.

S3+CloudFront for the SPA, a container service for the API, and RDS PostgreSQL 16, with encryption at rest and TLS in transit. Alternatives considered: GCP, Azure.

**Related:** ARCH-DEPLOY-TOPOLOGY
<!-- sdlc:auto:end narrative -->

<!-- sdlc:auto:start building-blocks -->
## Building Block View

| ID | Name | Technology | Responsibility | Depends on |
|---|---|---|---|---|
| frontend | Bookshelf SPA | Vue 3 | Vue 3 single-page app serving sign-in/sign-up and the shelves/books screens; stores the opaque session token, sends it as Authorization: Bearer on every API call, and routes signed-out visitors to the sign-in page. | backend |
| backend | Bookshelf API | Spring Boot 4.1 | Spring Boot 4.1 REST API handling sign-up/sign-in/sign-out, opaque token session validation, shelf and book CRUD, per-user isolation, duplicate-name and capacity rules, and bcrypt password hashing. | database |
| database | PostgreSQL Database | PostgreSQL 16 | Stores users, sessions, shelves and books with per-user uniqueness constraints and cascade deletes; single source of truth for all app data. | — |

```mermaid
graph TD
  c_frontend["Bookshelf SPA"]
  c_backend["Bookshelf API"]
  c_database["PostgreSQL Database"]
  c_frontend --> c_backend
  c_backend --> c_database
```
<!-- sdlc:auto:end building-blocks -->

<!-- sdlc:auto:start runtime -->
## Runtime View

### Sign up and auto sign-in

A visitor submits email and password. The API validates both are present, rejects a duplicate email, bcrypt-hashes the password, creates the user, opens a session, and returns an opaque token in the body which the SPA stores.

- **Components:** frontend, backend, database
- **Modules:** AuthController, AuthService, UserRepository, SessionRepository, PasswordEncoder
- **Key functions:** signUp(email, password), hashPassword(raw), createSession(userId), findByEmail(email)

```mermaid
sequenceDiagram
  participant U as SPA
  participant A as AuthController
  participant S as AuthService
  participant DB as PostgreSQL
  U->>A: POST /api/auth/signup email+password
  A->>S: signUp(email, password)
  S->>DB: findByEmail(email)
  DB-->>S: none
  S->>S: bcrypt hash password
  S->>DB: insert user
  S->>DB: insert session token
  S-->>A: token + user
  A-->>U: 201 token in body
  U->>U: store token
```

### Add a book with capacity and ownership checks

An authenticated user adds a book to a shelf they own. The API resolves the session token, confirms the shelf belongs to the user (else not found), checks the shelf is below MAX_BOOKS_PER_SHELF, validates title and author, then inserts the book as unread.

- **Components:** frontend, backend, database
- **Modules:** AuthFilter, BookController, BookService, ShelfRepository, BookRepository
- **Key functions:** resolveSession(token), addBook(userId, shelfId, title, author), countByShelfId(shelfId), findByIdAndUserId(shelfId, userId)

```mermaid
sequenceDiagram
  participant U as SPA
  participant F as AuthFilter
  participant C as BookController
  participant S as BookService
  participant DB as PostgreSQL
  U->>F: POST /api/shelves/{id}/books Bearer token
  F->>DB: resolve session token
  DB-->>F: userId
  F->>C: authorized request
  C->>S: addBook(userId, shelfId, title, author)
  S->>DB: find shelf by id and userId
  DB-->>S: shelf or none
  S->>DB: count books on shelf
  DB-->>S: count
  S->>S: check count < MAX_BOOKS_PER_SHELF
  S->>DB: insert book is_read=false
  S-->>C: book
  C-->>U: 201 book
```

### Create or rename a shelf with per-user unique name

An authenticated user creates or renames a shelf. The API validates name length 1-100, and relies on a per-user unique constraint; a conflict is mapped to a 'name is taken' message. Uniqueness is scoped to the owner only.

- **Components:** frontend, backend, database
- **Modules:** ShelfController, ShelfService, ShelfRepository
- **Key functions:** createShelf(userId, name), renameShelf(userId, shelfId, name), existsByUserIdAndName(userId, name)

```mermaid
sequenceDiagram
  participant U as SPA
  participant C as ShelfController
  participant S as ShelfService
  participant DB as PostgreSQL
  U->>C: POST /api/shelves name Bearer token
  C->>S: createShelf(userId, name)
  S->>S: validate length 1-100
  S->>DB: insert shelf (unique userId+name)
  alt name exists for user
    DB-->>S: constraint violation
    S-->>C: name is taken
    C-->>U: 409 name is taken
  else ok
    DB-->>S: shelf
    S-->>C: shelf
    C-->>U: 201 shelf
  end
```
<!-- sdlc:auto:end runtime -->

<!-- sdlc:auto:start deployment-view -->
## Deployment View

| Name | Service | Runtime | Scaling | Environment |
|---|---|---|---|---|
| SPA Host | Vue 3 static build served from S3 + CloudFront | Static assets | CDN edge, no app scaling | dev |
| API Service | Spring Boot 4.1 API | JVM 21 container on AWS (ECS/App Runner) | 1 instance in dev, horizontally scalable | dev |
| Database | PostgreSQL 16 | Amazon RDS for PostgreSQL 16 | single instance in dev | dev |

| Source | Target | Protocol |
|---|---|---|
| SPA Host | API Service | HTTPS |
| API Service | Database | TCP/TLS (JDBC) |

```mermaid
graph LR
  n_SPA_Host["SPA Host<br/>Vue 3 static build served from S3 + CloudFront"]
  n_API_Service["API Service<br/>Spring Boot 4.1 API"]
  n_Database["Database<br/>PostgreSQL 16"]
  n_SPA_Host -->|"HTTPS"| n_API_Service
  n_API_Service -->|"TCP/TLS (JDBC)"| n_Database
```
<!-- sdlc:auto:end deployment-view -->

<!-- sdlc:auto:start decisions -->
## Architecture Decisions

| Layer | Choice | ADR |
|---|---|---|
| Frontend | Vue 3 | [ADR-0001](adr/frontend.md) |
| Backend | Spring Boot 4.1 | [ADR-0002](adr/backend.md) |
| Database | PostgreSQL 16 | [ADR-0003](adr/database.md) |
| Cloud | AWS | [ADR-0004](adr/cloud.md) |
<!-- sdlc:auto:end decisions -->

<!-- sdlc:auto:start links -->
## Related Documents

- [Data Model](data-model.md)
- [API Specification](api/openapi.yaml)
- [Architecture Decision Records](adr/README.md)
<!-- sdlc:auto:end links -->
