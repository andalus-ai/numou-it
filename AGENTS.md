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
# Agent Guidance

## Purpose

`numou-it` owns IT and software-delivery domain capabilities. It is an industry extension of the neutral `numou-project` foundation, not a second generic project-management implementation.

## Required architecture rules

- Read `docs/architecture/DOMAIN-BOUNDARIES.md` before changing domain models or dependencies.
- Read the Numou capability catalog and reuse existing Numou modules before creating new abstractions.
- Keep generic project lifecycle, tasks, WBS, milestones, dependencies, scheduling and portfolio in `numou-project`.
- Keep IT-specific backlog semantics, sprint execution, source-control integration, CI/CD, releases, deployments and technical delivery workflows here.
- Do not make Project depend on IT; dependency direction is IT -> Project public contracts.
- Do not duplicate Finance, Workforce, Document, Asset, Identity, Security, Notification or Workflow capabilities.
- Keep provider-specific integrations behind adapters.
- Preserve tenant isolation, idempotency, auditability and versioned contracts.
- Follow the Quarkus 4.x and Java baseline defined by Numou Foundation; do not independently pin framework versions without an approved compatibility reason.
- Do not move or delete existing code or migrations without an evidence-based ownership and migration plan.

## Working procedure

1. Inspect existing modules and catalog entries before adding a module.
2. Identify the bounded context and authoritative owner.
3. Add or update tests with every behavior change.
4. Update module catalog, architecture docs and dependency evidence.
5. Verify standalone and supported modular composition builds.
