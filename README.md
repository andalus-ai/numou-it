# Numou IT

Industry-specific capabilities for software delivery, IT project execution and IT service management, built on the neutral Numou Project foundation.

## Ownership

This repository owns IT-specific workflows and domain rules, not generic project-management primitives.

Candidate capability areas (not a claim that these are implemented):
- Software delivery: product backlog, epics, stories, defects, sprint execution and delivery metrics.
- Engineering delivery: repository/code-review references, build pipelines, release trains and deployment integrations.
- IT service management: incidents, service requests, problems, change enablement and service-level policies.
- Configuration and operations: service/component relationships, operational ownership and change impact.

Consume generic project lifecycle, work items, milestones, dependencies, scheduling and portfolio from [numou-project](https://github.com/andalus-ai/numou-project). Reuse canonical Identity/Security, Workforce, Document, Notification, Workflow, Asset and other Numou capabilities.

## Initial implementation

The initial vertical slice includes the framework-neutral ITSM incident domain and application boundary. The JDBC runtime foundation provides a shared transaction context, transactional audit append and outbox envelope append. Incident application orchestration now reuses the shared ITSM application-kernel execution context, unit-of-work, idempotency, audit and event contracts. PostgreSQL incident persistence uses tenant-qualified keys and optimistic version checks; audit and outbox writes can share the same JDBC transaction.

Budget plans, allocations and balances belong to
[`numou-budget`](https://github.com/andalus-ai/numou-budget). Numou IT may
reference budget decisions but must not duplicate budget ownership.

## Architecture documents
- [Capability ownership and domain boundaries](docs/architecture/IT-CAPABILITY-OWNERSHIP.md)
- [Architecture decisions](docs/architecture/DECISIONS.md)
- [Implementation roadmap](docs/architecture/IMPLEMENTATION-ROADMAP.md)

## Architecture rules
- Specialize generic Project work items only through documented extension contracts; do not fork project identity or lifecycle.
- Keep IT-specific state machines and invariants here.
- Integrate through public APIs, SPI ports and versioned events; never reach into private classes or tables in another repository.
- Keep integrations optional and independently deployable.
- Preserve tenant isolation, actor authorization, idempotency, auditability and event reliability.
- Distinguish source presence, Maven model validity, artifact publication and clean consumer verification.

## Initial implementation sequence
1. Inventory requirements and define bounded contexts/capability ownership.
2. Define dependency on Project public contracts and extension points.
3. Create domain/application/SPI/adapter modules only for validated capabilities.
4. Add IT-specific persistence, migrations and contract tests.
5. Add integration tests against a published Project contract fixture.
6. Document deployment profiles and optional integrations.

Do not create placeholder features merely to fill out a module tree.


## Project extension integration

Consume the published public SPI from [Numou Project](https://github.com/andalus-ai/numou-project) only after verifying artifact publication and clean external Maven resolution. IT owns backlog, sprint, release, deployment, incident, problem, service-request and change-management state. Project owns generic project identity and lifecycle. Use a neutral project-to-extension resource reference; never add IT-specific fields to Project aggregates, import Project private implementation classes, or share persistence tables. Removing a link must not cascade-delete an IT resource. Tenant and actor authorization must use trusted runtime context.
