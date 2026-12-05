# Initial Data Model

Proposed entities:

- User
- Organization
- OrganizationMember
- Project
- Environment
- Job
- JobAttempt
- Worker
- WorkerHeartbeat
- UsageRecord

## Ownership

The Control Plane owns persistent application metadata.

The Worker Engine does not own the authoritative job lifecycle state.

This model is an initial design and will be refined before database migrations are created.
