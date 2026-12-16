# Deployment Guide

> Maintained by QuorQ AI SDLC. Text between `sdlc:auto` markers is regenerated; anything outside them is yours and is kept.

<!-- sdlc:auto:start how-it-deploys -->
Pushes to `main` run `.github/workflows/deploy.yml`, which builds the API image (if there is a backend) and deploys the SPA to AWS Amplify. Commits touching only `docs/sdlc/**` don't deploy. Deployments can also be started from the platform's Deployment tab.
<!-- sdlc:auto:end how-it-deploys -->

<!-- sdlc:auto:start environments -->
| Name | Service | Runtime | Scaling | Environment |
|---|---|---|---|---|
| SPA Host | Vue 3 static build served from S3 + CloudFront | Static assets | CDN edge, no app scaling | dev |
| API Service | Spring Boot 4.1 API | JVM 21 container on AWS (ECS/App Runner) | 1 instance in dev, horizontally scalable | dev |
| Database | PostgreSQL 16 | Amazon RDS for PostgreSQL 16 | single instance in dev | dev |
<!-- sdlc:auto:end environments -->

<!-- sdlc:auto:start live -->
**Frontend URL:** https://p110ed70ba7d7.dshared.amplifyapp.local

**Backend URL:** https://110ed70ba7d7.local.awsapprunner.local

**Database:** PostgreSQL · aisdlc_110ed70ba7d7

**Version:** 096e4efefd5d

**Commit:** `096e4ef`

**Finished:** 2026-12-16
<!-- sdlc:auto:end live -->

<!-- sdlc:auto:start topology -->
```mermaid
graph LR
  n_SPA_Host["SPA Host<br/>Vue 3 static build served from S3 + CloudFront"]
  n_API_Service["API Service<br/>Spring Boot 4.1 API"]
  n_Database["Database<br/>PostgreSQL 16"]
  n_SPA_Host -->|"HTTPS"| n_API_Service
  n_API_Service -->|"TCP/TLS (JDBC)"| n_Database
```
<!-- sdlc:auto:end topology -->
