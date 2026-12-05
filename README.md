# Aether

**The fabric of distributed intelligence.**

Aether is a self-hosted developer infrastructure platform for deploying applications, executing distributed workloads, orchestrating workflows, and monitoring systems.

## Overview

Aether aims to unify essential developer infrastructure capabilities into one platform.

Developers will be able to connect applications, execute background jobs across distributed workers, automate complex workflows, monitor execution, and investigate failures with AI assistance.

## Planned Features

- **Application Deployment:** Build and deploy applications from GitHub repositories using Docker.
- **Distributed Job Execution:** Distribute workloads across workers with retries, scheduling, and failure handling.
- **Workflow Orchestration:** Create workflows with dependencies, parallel execution, and recovery.
- **Observability:** Centralized logs, metrics, traces, and system health monitoring.
- **AI Operations Assistant:** AI-powered incident investigation, failure analysis, and workflow assistance.

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | Next.js, TypeScript |
| Control Plane | Java, Spring Boot |
| Worker Engine | Go |
| Execution Engine | Rust |
| Database | PostgreSQL, pgvector |
| Caching | Redis |
| Messaging | Apache Kafka |
| Containerization | Docker |
| Monitoring | Prometheus, Grafana, OpenTelemetry |

## Repository Structure

```text
aether/
├── apps/
│   └── web/
├── services/
│   ├── control-plane/
│   ├── worker-engine/
│   └── execution-engine/
├── contracts/
│   ├── openapi/
│   ├── protobuf/
│   └── events/
├── infrastructure/
├── docs/
└── scripts/
```

## Development Approach

Development will begin with the core platform and gradually introduce distributed execution, workflow orchestration, AI capabilities, deployment management, and observability.

The architecture will prioritize modularity, scalability, reliability, security, and maintainability.

## Project Status

**Status:** Planning / Initial Development

Aether is under active development. Features, architecture, and technology choices may evolve as implementation progresses.

---

*Built to explore and engineer the foundations of modern distributed systems.*
