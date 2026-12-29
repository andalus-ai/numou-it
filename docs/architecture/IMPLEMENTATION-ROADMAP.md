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
- Refactor Incident application to consume the shared application kernel rather than retain its original local execution-context/port definitions. (M11 PR open.)
- Ensure adapters implement audit and outbox append in the same transaction as aggregate persistence.

Exit criteria:
- All Problem and Change commands have application-level authorization, tenant-scoped access, idempotency and concurrency tests.
- Approval/rejection evidence is immutable and attributable.
- Incident, Problem and Change share the same trusted execution-context and transaction conventions.

## M07 — Service portfolio and configuration relationships
Status: initial domain and application foundation implemented.

Implemented:
- IT service definition, ownership reference, criticality and lifecycle (draft, active, suspended, retired).
- Service offerings with publication gated on active parent service.
- Typed configuration node references for IT services, Numou Asset references and external configuration items; no asset master data is copied.
- Versioned, tenant-scoped configuration relationships with effective-time boundaries.
- Bounded impact traversal with tenant filtering, cycle detection and depth-limit reporting.
- Framework-neutral application ports for service/offering persistence, authorization, external reference validation, transactional audit/events, and idempotency.

Remaining:
- Validate source and target reference versions against current authoritative records in adapters and reject stale links.
- Add service/asset/CI referential-integrity tests and broader application tests for tenant isolation, authorization, idempotency, optimistic concurrency and transactional rollback.
- Define relationship cardinality and permitted direction rules per relationship type.
- Add persistence constraints and relationship history/closure use cases before production adapters.

Exit criteria:
- Referential integrity policy and relationship versioning.
- No hidden cross-repository joins or copied Asset master data.
- Impact analysis tests for cycles, stale references, depth limits and tenant isolation.

## M08 — Release and operational readiness governance
- Own release approval, risk acceptance, change-window alignment, rollback readiness and operational acceptance.
- Consume repository/build/deployment evidence from Numou Developer.
- Keep provider-specific integrations and execution adapters outside the IT domain.

Exit criteria:
- Provider-neutral evidence contracts.
- Approval and policy tests.
- Evidence provenance and replay-safe ingestion.

## M08 — Release and operational readiness governance
Status: initial domain and application foundation implemented.

Implemented:
- Provider-neutral release readiness aggregate linked to an IT service and approved change reference.
- Immutable source evidence references with type, source, external reference, source version, digest, observation time and actor.
- Evidence tenant validation and duplicate-reference rejection.
- Review, approval/rejection and operational acceptance lifecycle.
- Separation of proposer and decision-maker; policy-driven mandatory evidence gates.
- Framework-neutral application ports for authorization, service/change reference validation, persistence, idempotency, audit and events.

Remaining:
- Add append-only decision history and policy-version capture.
- Add evidence revocation/supersession and source signature verification.
- Add application tests for tenant isolation, authorization, idempotency, concurrency and transactional rollback.
- Add persistence uniqueness constraints and align release scheduling with ITSM Change windows.

Exit criteria:
- Evidence provenance and replay-safe ingestion.
- Approval policy tests and immutable decision history.
- No provider SDKs or deployment execution in Numou IT.

## M09 — Service-level management and reporting
Status: initial SLA policy, business-calendar and application foundation implemented.

Implemented:
- Tenant/service-scoped SLA policy with effective intervals, version and priority-specific response/resolution targets.
- Explicit IANA-zone business calendar with weekly hours and local-date holiday handling.
- Business-minute deadline calculation and elapsed business-time calculation.
- SLA clock snapshots policy identity/version and response/resolution deadlines.
- Independent response/resolution recording and deterministic breach evaluation.
- Application ports for incident/service reference validation, policy/calendar lookup, authorization, tenant-scoped persistence, idempotency, audit/events and deduplicated breach reporting.

Remaining:
- Add pause/suspension intervals and customer-wait exclusions.
- Add availability SLO windows and normalized measurement aggregation.
- Support split shifts, overnight hours and calendar exceptions.
- Add DST/property-based tests and broad application tests.
- Persist immutable policy/calendar snapshots and retention/privacy rules.

Exit criteria:
- Time-zone/calendar correctness tests, including DST boundaries.
- Reproducible breach calculations and policy versioning.
- Tenant-safe, replay-safe breach reporting and documented data retention/privacy requirements.

## M10 — Runtime adapters and product composition
Status: initial JDBC transaction foundation implemented; runtime composition and provider adapters remain outstanding.

Implemented:
- JDBC unit-of-work adapter with nested transaction participation and rollback-only propagation.
- Shared connection context for ITSM repositories, audit append and transactional outbox append.
- PostgreSQL migration for tenant-qualified audit and outbox envelopes.

Remaining:
- Add tenant-qualified aggregate repositories and migration execution wiring.
- Add outbox claiming, leases, retry/backoff and publication adapter using shared Numou event contracts.
- Add Quarkus 4.x bootstrap/REST/security integration after validating shared runtime and security adapter APIs.
- Add standalone and modular-monolith composition profiles.
- Add Testcontainers rollback, concurrency, migration and outbox contract tests.

Do not create every candidate Maven module up front. Split adapters only when independent lifecycle, persistence, release cadence or composition needs justify it.

## M12 — Tenant-scoped incident PostgreSQL persistence

Status: initial JDBC incident repository and aggregate reconstitution implemented; database integration verification remains outstanding.

Implemented:
- PostgreSQL incident table keyed by (tenant_id, incident_id), with tenant-scoped status and assignee indexes.
- JDBC repository uses tenant-qualified lookup and update predicates.
- Optimistic update requires the expected persisted version and exactly one aggregate version increment.
- Aggregate reconstitution restores persisted lifecycle state without replaying commands and validates required/ordered lifecycle timestamps.
- Incident persistence uses the shared JDBC transaction context, allowing aggregate writes, audit append and outbox append to commit or roll back together.
- Domain tests cover persisted aggregate reconstitution and invalid lifecycle timestamps.

Remaining:
- Add Testcontainers PostgreSQL tests for migrations, tenant isolation, inserts, updates, stale writes and rollback across incident/audit/outbox.
- Verify PostgreSQL driver behavior and migration execution under the selected Quarkus runtime.
- Add repository integration coverage for malformed/corrupt persisted rows and schema compatibility.
- Add repository-level paging/filtering contracts without exposing cross-tenant query paths.

Exit criteria:
- Cross-tenant reads and writes are impossible through repository APIs and SQL predicates.
- Concurrent updates fail deterministically without partial audit/outbox writes.
- A clean consumer build applies migrations and passes PostgreSQL integration tests.


## M13 — PostgreSQL incident integration verification

Status: Testcontainers integration suite authored; execution pending Docker-enabled CI.

Implemented:
- Test-scoped PostgreSQL, Flyway and Testcontainers dependencies.
- Real PostgreSQL migration verification for V001 and V002.
- Tenant-isolation coverage for incident lookup.
- Optimistic-lock coverage for stale expected versions.
- Atomic rollback coverage across incident, audit and outbox writes through one JDBC unit of work.

Remaining:
- Run the persistence module tests in Docker-enabled CI and resolve failures.
- Add concurrent two-connection update tests, migration compatibility fixtures and malformed persisted-row coverage.
- Verify migration behavior under the selected Quarkus runtime.

Exit criteria:
- PostgreSQL integration suite passes in CI.
- Migrations apply cleanly to an empty database.
- Tenant isolation, optimistic concurrency and cross-table rollback are demonstrated against PostgreSQL.
