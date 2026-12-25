# Numou IT — Agent and contributor guidelines

## Before changing code
1. Read README.md and relevant capability/architecture documents.
2. Inspect requirements, code, APIs, events, migrations and tests before adding abstractions.
3. Generic project identity, lifecycle, work items, milestones, dependencies, scheduling and portfolio belong to numou-project. IT-specific behavior belongs here.
4. Verify Maven parent and artifact publication before wiring cross-repository dependencies.

## Boundaries
- Do not duplicate Project, Identity, Security, Workforce, Document, Finance, Asset, Notification or Workflow domain models.
- Use the Project public extension SPI and published contracts; never depend on private classes or tables.
- Own IT-specific state machines, persistence and events here.
- Keep domain code independent of Quarkus, HTTP, SQL, brokers and vendor SDKs.
- Treat caller-supplied tenant/actor IDs as data, not authorization; establish trusted context at application boundaries.
- Define idempotency and transactional outbox/inbox behavior for retried commands and durable side effects.
- Keep integrations optional. Removing a Project link must not cascade-delete an IT-owned resource.

## Quality gates
- Test domain invariants and state transitions.
- Test authorization, tenant isolation, idempotency and transaction behavior.
- Add database integration tests for constraints, migrations and concurrency.
- Run narrow tests, then Maven reactor and repository validation.
- Report skipped tests and environmental blockers accurately.

## Change management
Record cross-repository decisions in ADRs. Include API/event/schema compatibility, migration implications, tests and risks in milestone PRs. Do not delete code, rewrite migration history or merge PRs without explicit authorization.
