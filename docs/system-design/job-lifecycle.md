# Distributed Job Lifecycle

Initial job states:

PENDING -> QUEUED -> RUNNING -> SUCCEEDED

Failure path:

RUNNING -> RETRYING -> QUEUED

Terminal failure:

RUNNING -> FAILED

Other terminal states:

CANCELLED
TIMED_OUT

## Design requirements

- Jobs must have stable identifiers.
- Retries must account for idempotency.
- Workers must report heartbeats.
- Execution timeouts must be enforced.
- A worker failure must not silently lose a job.
- Job state transitions must be validated by the Control Plane.
