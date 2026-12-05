# ADR-0001: Adopt a Monorepo

Status: Accepted

## Context

Aether contains components written in multiple languages. Keeping them in separate repositories initially would complicate shared contracts and coordinated changes.

## Decision

Use one repository with independently runnable applications and services.

## Consequences

- Shared API contracts have a single source of truth.
- Services can still have independent build and deployment pipelines.
- CI should eventually run only the relevant component checks.
- Service internals must not become tightly coupled.
