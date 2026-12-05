# Job Domain Events

Initial event catalogue for Aether.

## JobSubmitted

Published when a project submits a new job.

Fields:
- eventId
- jobId
- projectId
- jobType
- occurredAt

## JobAssigned

Published when a worker is selected for execution.

Fields:
- eventId
- jobId
- workerId
- occurredAt

## JobCompleted

Published when execution finishes.

Fields:
- eventId
- jobId
- workerId
- status
- durationMs
- occurredAt

## JobFailed

Published when an execution attempt fails.

Fields:
- eventId
- jobId
- workerId
- error
- attempt
- occurredAt

These are proposed contracts, not yet connected to a message broker.
