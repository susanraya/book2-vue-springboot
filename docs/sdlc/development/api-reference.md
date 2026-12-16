# API Reference

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start endpoints -->
| Method | Path | Handler | Source | Summary |
|---|---|---|---|---|
| POST | /api/auth/login | postApiAuthLogin | `backend/src/main/java/app/auth/AuthController.java:59` | Sign in; returns an opaque session token in the body. Failure gives one generic message not |
| POST | /api/auth/logout | postApiAuthLogout | `backend/src/main/java/app/api/ApiController.java:66` | End the current session by revoking the token server-side. |
| POST | /api/auth/signup | postApiAuthSignup | `backend/src/main/java/app/auth/AuthController.java:40` | Create an account with email and password (both required, email unique) and start a session. |
| DELETE | /api/books/{bookId} | deleteApiBooksByBookid | `backend/src/main/java/app/api/ApiController.java:167` | Delete a book the user owns. |
| PATCH | /api/books/{bookId} | patchApiBooksByBookid | `backend/src/main/java/app/api/ApiController.java:156` | Toggle a book's read state; title and author are not editable. |
| GET | /api/me | getApiMe | `backend/src/main/java/app/api/ApiController.java:81` | Return the signed-in user; used by the SPA route guard. |
| GET | /api/shelves | getApiShelves | `backend/src/main/java/app/api/ApiController.java:90` | List the signed-in user's shelves (own only). |
| POST | /api/shelves | postApiShelves | `backend/src/main/java/app/api/ApiController.java:99` | Create a shelf; name 1-100 chars, unique per user. |
| DELETE | /api/shelves/{shelfId} | deleteApiShelvesByShelfid | `backend/src/main/java/app/api/ApiController.java:121` | Delete a shelf the user owns and all its books (cascade). |
| PATCH | /api/shelves/{shelfId} | patchApiShelvesByShelfid | `backend/src/main/java/app/api/ApiController.java:109` | Rename a shelf the user owns; same validation and uniqueness as create. |
| GET | /api/shelves/{shelfId}/books | getApiShelvesByShelfidBooks | `backend/src/main/java/app/api/ApiController.java:133` | List a shelf's books newest-first (no pagination); each shows title, author, read state. |
| POST | /api/shelves/{shelfId}/books | postApiShelvesByShelfidBooks | `backend/src/main/java/app/api/ApiController.java:144` | Add a book (title and author required) to a shelf below capacity; defaults to unread. |
| GET | /health | health | `backend/src/main/java/app/HealthController.java:11` | — |
<!-- sdlc:auto:end endpoints -->

<!-- sdlc:auto:start drift -->
_Code matches the designed API._
<!-- sdlc:auto:end drift -->

<!-- sdlc:auto:start source -->
Generated from commit `07e1faa`
<!-- sdlc:auto:end source -->
