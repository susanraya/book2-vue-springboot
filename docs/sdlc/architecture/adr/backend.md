<!-- sdlc:auto:start adr -->
# ADR-0002: Use Spring Boot 4.1 for Backend

Status: Accepted  
Date: 2026-12-16

## Context and Problem Statement

Which Backend technology does the project use? Decided in architecture v1.

## Considered Options

- Spring Boot 4.1
- Quarkus
- Micronaut

## Decision Outcome

Chosen option: Spring Boot 4.1, because Approved stack. Hosts the REST API, bcrypt hashing via Spring Security crypto, an auth filter that resolves opaque session tokens, and JPA repositories enforcing per-user queries.

## Consequences

Custom opaque-token session store is a little more code than stateless JWT, but gives server-side revoke on sign-out and expiry as required.
<!-- sdlc:auto:end adr -->