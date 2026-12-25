# Numou IT Implementation Roadmap

Status: active implementation sequence
Date: 2026-12-25

This roadmap deliberately sequences domain design before implementation. It does not imply that all listed capabilities must become separate modules.

## M00 — Repository and ownership baseline
- Keep `numou-it` neutral across IT organizations and industries.
- Establish ownership against Project, Developer, Support, Asset and shared Numou capabilities.
- Keep the repository build-free until the dependency and module layout are validated.

Exit criteria:
- Capability ownership matrix reviewed.
- No unresolved overlap with canonical Numou repositories.
- Architecture guardrails and contribution entry points are discoverable.

## M01 — Domain discovery and lifecycle contracts
Priority: highest

Specify workflows and state machines for:
- IT demand intake and decision;
- incident and major incident;
- problem and known error;
- service request and fulfillment;
- change assessment, approval, scheduling, implementation and review;
- service catalog and service ownership;
- release governance and operational readiness.

For each workflow define:
- aggregate root and invariants;
- allowed state transitions and terminal states;
- roles/authorization decisions;
- tenant boundaries;
- idempotency and concurrency behavior;
- audit evidence and events;
- relationships to Project, Developer, Asset and Workforce.

Exit criteria:
- Domain glossary and lifecycle diagrams.
- Command/event contract drafts.
- Explicit ownership for service catalog, configuration relationships and service-level management.

## M02 — Foundation and contract integration
- Verify the Project SPI publication and external Maven resolution.
- Decide whether IT needs one extension registration per capability or a single IT extension with typed resource references.
- Define IT public API/SPI contracts without importing Project implementation classes.
- Establish tenant/actor context integration with Numou Foundation.
- Establish event envelope, audit, outbox/inbox and idempotency conventions from canonical Numou contracts.

Exit criteria:
- Clean consumer fixture resolves all required published artifacts.
- Contract compatibility tests cover extension references and event versions.
- No private cross-repository dependency or shared database access.

## M03 — First vertical slice: ITSM incident
Recommended first implementation slice because it exercises the IT domain lifecycle without requiring a broad developer-platform integration.

Scope:
- incident registration and classification;
- impact/urgency-derived priority policy (configurable and explainable);
- assignment and escalation references;
- acknowledge, investigate, restore, resolve and close transitions;
- major-incident flag/coordination metadata;
- audit trail, idempotency and versioned domain events;
- optional Project work-item link for remediation;
- optional Notification and Document adapters.

Non-goals:
- full service desk UI;
- generic ticketing;
- monitoring ingestion platform;
- automated infrastructure remediation.

Exit criteria:
- Domain tests for every valid/invalid transition.
- Tenant isolation and authorization tests.
- Concurrent update and idempotent retry tests.
- Persistence constraints/migration tests.
- Outbox publication and consumer deduplication tests.

## M04 — Incident application boundary
- Add framework-neutral incident commands and use cases around the domain aggregate.
- Resolve tenant and actor context from trusted runtime authentication; never trust request-supplied tenant/actor identifiers.
- Define ports for tenant-scoped persistence, authorization, assignee eligibility, unit of work, idempotency, audit and transactional event/outbox append.
- Enforce expected aggregate versions and tenant-scoped reads at the application boundary.
- Keep HTTP, Quarkus, database and provider adapters outside the application module.

Exit criteria:
- Use-case tests cover authorization, tenant isolation, idempotent replay, stale versions and transactional rollback.
- Audit and event records commit atomically with aggregate changes through the adapter's unit-of-work/outbox implementation.
- Application module depends on the domain only.

## M05 — Problem and change enablement
Status: initial domain models implemented; application orchestration and adapters remain outstanding.

Implemented:
- Separate Problem aggregate with incident references, investigation, root-cause and workaround records, known-error state, resolution and closure.
- Separate Change aggregate with assessment, risk classification, approval/rejection, bounded scheduling window, implementation evidence reference and post-implementation review.
- Domain tests for key lifecycle constraints.

Remaining:
- Add tenant-scoped application use cases, authorization and separation-of-duties policies.
- Add change-window collision/calendar policy through a dedicated policy port.
- Define immutable approval/rejection decision history and audit/outbox integration.
- Link to Project remediation work and Developer release/build evidence through versioned public references only.

Exit criteria:
- Independent lifecycles and explicit relationship cardinality.
- Change collision/calendar policy and concurrency tests.
- Auditable approvals and immutable decision history.

## M06 — Problem and change application boundaries
Status: initial framework-neutral application services implemented.

Implemented:
- Shared ITSM application kernel for trusted tenant/actor context and transactional unit-of-work, idempotency, audit and event ports.
- Problem use cases for opening, linking tenant-visible incidents, investigation, root-cause/workaround documentation, known-error marking, resolution and closure.
- Change use cases for proposal, assessment, problem linking, approval request, approval/rejection, scheduling, implementation evidence, review and cancellation.
- Tenant-scoped repository ports, authorization checks, optimistic version checks, server-derived idempotency fingerprints and policy ports for approval separation-of-duties and change-window availability.

Remaining:
- Persist immutable approval/rejection decision history in the Change aggregate.
- Add focused application tests for tenant isolation, denied authorization, idempotent replay, stale versions, rollback and policy enforcement.
- Refactor Incident application to consume the shared application kernel rather than retain its original local execution-context/port definitions.
- Ensure adapters implement audit and outbox append in the same transaction as aggregate persistence.

Exit criteria:
- All Problem and Change commands have application-level authorization, tenant-scoped access, idempotency and concurrency tests.
- Approval/rejection evidence is immutable and attributable.
- Incident, Problem and Change share the same trusted execution-context and transaction conventions.

## M07 — Service portfolio and configuration relationships
- Define service and service-offering ownership.
- Model service dependencies and configuration relationships.
- Reference Asset records; do not duplicate asset master data.
- Support impact traversal with bounded depth, tenant filtering and cycle handling.

Exit criteria:
- Referential integrity policy and relationship versioning.
- No hidden cross-repository joins.
- Impact analysis tests for cycles, stale references and tenant isolation.

## M08 — Release and operational readiness governance
- Own release approval, risk acceptance, change-window alignment, rollback readiness and operational acceptance.
- Consume repository/build/deployment evidence from Numou Developer.
- Keep provider-specific integrations and execution adapters outside the IT domain.

Exit criteria:
- Provider-neutral evidence contracts.
- Approval and policy tests.
- Evidence provenance and replay-safe ingestion.

## M09 — Service-level management and reporting
- Define service calendars, SLO/SLA policy, measurement windows and breach evaluation.
- Consume measurements from supported observability/telemetry sources.
- Keep raw telemetry and time-series storage outside this repository.

Exit criteria:
- Time-zone/calendar correctness tests.
- Reproducible breach calculations and policy versioning.
- Data retention and privacy requirements documented.

## M10 — Runtime adapters and product composition
Only after domain contracts stabilize:
- add Quarkus 4.x adapters using the shared Numou platform;
- add PostgreSQL persistence and migrations;
- add REST/event adapters as required;
- support standalone and modular composition profiles;
- add Testcontainers and consumer contract tests.

Do not create every candidate Maven module up front. Start with the smallest coherent vertical slice and split modules when independent lifecycle, persistence, release cadence or composition needs justify it.
