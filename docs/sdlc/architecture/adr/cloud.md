<!-- sdlc:auto:start adr -->
# ADR-0004: Use AWS for Cloud

Status: Accepted  
Date: 2026-12-16

## Context and Problem Statement

Which Cloud technology does the project use? Decided in architecture v1.

## Considered Options

- AWS
- GCP
- Azure

## Decision Outcome

Chosen option: AWS, because Approved stack. S3+CloudFront for the SPA, a container service for the API, and RDS PostgreSQL 16, with encryption at rest and TLS in transit.

## Consequences

Managed RDS adds cost over a self-run database but removes operational burden for the MVP.
<!-- sdlc:auto:end adr -->