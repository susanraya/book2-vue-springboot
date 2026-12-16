<!-- sdlc:auto:start adr -->
# ADR-0003: Use PostgreSQL 16 for Database

Status: Accepted  
Date: 2026-12-16

## Context and Problem Statement

Which Database technology does the project use? Decided in architecture v1.

## Considered Options

- PostgreSQL 16
- MySQL
- SQLite

## Decision Outcome

Chosen option: PostgreSQL 16, because Approved stack. Holds users, sessions, shelves and books with a per-user unique index on shelf names and ON DELETE CASCADE from shelves to books.

## Consequences

A relational store is ideal here; no NoSQL need given the simple, strongly related data.
<!-- sdlc:auto:end adr -->