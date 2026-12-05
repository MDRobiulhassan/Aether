# Shared Contracts

Contracts define communication formats between Aether components.

- OpenAPI: Public HTTP APIs
- Protobuf: Internal service communication
- Events: Asynchronous domain event definitions

Services should consume shared contracts instead of depending on each other's internal models.
