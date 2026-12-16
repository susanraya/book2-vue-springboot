<!-- sdlc:auto:start adr -->
# ADR-0001: Use Vue 3 for Frontend

Status: Accepted  
Date: 2026-12-16

## Context and Problem Statement

Which Frontend technology does the project use? Decided in architecture v1.

## Considered Options

- Vue 3
- React
- Svelte

## Decision Outcome

Chosen option: Vue 3, because Approved stack. Built as a Vue 3 SPA with vue-router guards that keep signed-out visitors on sign-in/sign-up and attach the stored Bearer token to API calls.

## Consequences

SPA needs its own auth-state handling (token in storage) since it shares no origin or cookie with the API.
<!-- sdlc:auto:end adr -->