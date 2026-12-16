# Sprint Plan

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start sprints -->
## Sprint 1: Sprint 1

EPIC-001 Authentication and Access Control

Capacity: 30 points · Committed: 15

| Key | Type | Title | Points | Role | Depends on |
|---|---|---|---|---|---|
| US-001 | Story | Sign up with email and password | 5 | backend-agent | — |
| US-002 | Story | Sign in to my account | 5 | backend-agent | US-001 |
| US-004 | Story | Signed-out visitors see only the sign-in page | 3 | frontend-agent | US-002 |
| US-003 | Story | Sign out of my account | 2 | backend-agent | US-002 |

## Sprint 2: Sprint 2

EPIC-002 Shelf Management

Capacity: 30 points · Committed: 13

| Key | Type | Title | Points | Role | Depends on |
|---|---|---|---|---|---|
| US-006 | Story | Create a shelf | 3 | backend-agent | US-002 |
| US-007 | Story | Reject duplicate shelf names | 2 | backend-agent | US-006 |
| US-008 | Story | View my list of shelves | 2 | frontend-agent | US-006 |
| US-009 | Story | Rename a shelf | 3 | backend-agent | US-006, US-007 |
| US-010 | Story | Delete a shelf and its books | 3 | backend-agent | US-006 |

## Sprint 3: Sprint 3

EPIC-003 Book Management

Capacity: 30 points · Committed: 12

| Key | Type | Title | Points | Role | Depends on |
|---|---|---|---|---|---|
| US-011 | Story | Add a book to a shelf | 3 | backend-agent | US-006 |
| US-012 | Story | Reject adding to a full shelf | 2 | backend-agent | US-011 |
| US-013 | Story | View a shelf's books newest-first | 3 | frontend-agent | US-011 |
| US-014 | Story | Mark a book read or unread | 2 | backend-agent | US-011 |
| US-015 | Story | Delete a book | 2 | backend-agent | US-011 |

## Sprint 4: Sprint 4

Non-functional requirements and validation

Capacity: 30 points · Committed: 11

| Key | Type | Title | Points | Role | Depends on |
|---|---|---|---|---|---|
| US-017 | Story | Isolate each user's data | 8 | security-agent | US-006, US-011 |
| ↳ US-017-T1 | Task | Add ownership checks to shelf endpoints | — | backend-agent | — |
| ↳ US-017-T2 | Task | Add ownership checks to book endpoints | — | backend-agent | — |
| ↳ US-017-T3 | Task | Add cross-user isolation test suite | — | qa-agent | — |
| US-005 | Story | No password-reset flow | 1 | qa-agent | US-002 |
| US-016 | Story | Book title and author fixed after creation | 1 | qa-agent | US-014 |
| US-018 | Story | Free app with no billing or payments | 1 | qa-agent | — |

## Unscheduled

_Nothing unscheduled._
<!-- sdlc:auto:end sprints -->
