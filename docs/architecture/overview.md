# Aether Architecture Overview

Aether separates infrastructure management from distributed execution.

## Components

### Control Plane
Owns projects, job metadata, scheduling decisions, worker registration, and access control.

### Worker Engine
Receives assigned work, executes jobs, and reports execution results.

### Execution Engine
A future specialized component for lower-level execution and resource management.

### Dashboard
Provides visibility into projects, jobs, workers, and infrastructure activity.

## Initial execution lifecycle

1. A client submits a job.
2. The Control Plane validates and persists it.
3. A worker becomes eligible for assignment.
4. The worker executes the job.
5. The worker reports the result.
6. The Control Plane persists the final status.
7. The Dashboard displays execution information.

## Architecture direction

- Explicit service ownership
- Shared contracts
- Persistent execution metadata
- Retry and timeout policies
- Cloud-first infrastructure
- Independent service deployment
