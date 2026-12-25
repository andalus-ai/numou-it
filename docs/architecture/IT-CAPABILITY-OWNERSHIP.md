# Numou IT Capability Ownership

Status: architecture baseline
Scope: IT management and IT delivery domain
Last reviewed: 2026-12-25

## 1. Purpose

Numou IT provides reusable domain capabilities for governing and operating an organization's IT function: IT demand, IT delivery governance, service management, service configuration, operational change and service-level management.

It is not a second project-management engine, developer platform, generic support desk, asset registry or workflow engine.

The repository must support both:
- standalone deployment for an organization's IT function; and
- composition into a larger Numou modular monolith or service landscape.

## 2. Capability ownership

| Capability | Owner | Numou IT responsibility |
|---|---|---|
| Project identity, lifecycle, generic tasks/WBS, milestones, dependencies, schedules and portfolio | `numou-project` | Consume public contracts; add IT-specific policies only |
| IT demand and IT work classification | `numou-it` | Own demand intake, categorization, prioritization policy and IT decision records |
| Generic backlog/task execution | `numou-project` | Extend through the Project public extension contract; do not duplicate task aggregates |
| IT delivery governance | `numou-it` | Own IT-specific delivery gates, technical acceptance policy, release approval and operational readiness |
| Repository registration, developer workspace, API catalog, developer portal and provider integrations | `numou-developer` | Consume developer-platform contracts and references |
| CI/build automation execution, provider webhooks and normalized engineering signals | `numou-developer` | Consume execution evidence; own domain policy and approval decisions, not provider clients |
| Release/deployment governance | `numou-it` | Own release records, approvals, change windows, risk assessment and evidence references |
| Pipeline execution/deployment provider adapters | `numou-developer` or a dedicated execution capability if later justified | Do not build competing Git/CI/CD adapters here |
| IT incidents, problems, service requests and IT changes | `numou-it` | Own ITSM lifecycle, classification, priority, impact, escalation and resolution policy |
| Generic customer/member support cases and support channels | `numou-support` | Integrate only where an ITSM process needs a support channel; do not duplicate support inbox/case infrastructure |
| IT service catalog, service portfolio, service ownership and service-level policy | `numou-it` | Own IT service semantics and service commitments |
| Physical/logical asset lifecycle and inventory | `numou-asset` | Consume asset references; IT may own configuration relationships and service impact, not asset master records |
| Workforce/person/role lifecycle | `numou-workforce` | Consume workforce references for assignment and on-call responsibility |
| Document content, storage, versioning and retention | `numou-document` | Store document references and domain metadata only |
| Notifications and delivery channels | `numou-notification` | Emit domain notifications through contracts |
| Workflow runtime/orchestration | Canonical Numou workflow capability | Define IT process semantics; delegate orchestration |
| Budget plans, allocations, budget balances and budget control | `numou-budget` | Consume budget references and decision outcomes; do not own budget plans or balances |
| Money, billing, accounting and payments | `numou-finance` | Publish charge/cost references only when needed; do not own ledger or Money |

If another canonical Numou repository is later established for ITSM, CMDB or release governance, reassess this table before creating overlapping implementations.

## 3. Bounded contexts inside Numou IT

These are domain boundaries, not an instruction to create a Maven module for every row.

### 3.1 IT demand and governance
Owns IT demand submissions, demand classification, business justification, priority policy, architecture/security review references, decision outcomes and traceability to a Project.

Does not own generic project identity, project membership, generic task execution or portfolio infrastructure.

### 3.2 IT service management
Owns:
- Incident: service disruption, impact, urgency, priority, assignment, escalation, restoration and closure.
- Problem: recurring/unknown causes, investigation, known errors and remediation tracking.
- Service request: standardized request definitions, fulfillment policy and request lifecycle.
- Change: proposed change, risk/impact assessment, approval, scheduling, implementation evidence, review and closure.
- Major incident coordination and post-incident review.

A service request is not a generic support ticket. A support channel may create or display an ITSM record, but the ITSM lifecycle and policy remain here.

### 3.3 IT service portfolio and configuration
Owns IT service definitions, service offerings, service ownership, service dependencies, configuration-item relationships and impact analysis.

Asset master data remains in Numou Asset. A configuration item may reference an asset, software service, environment or external resource; it must not become a parallel asset registry.

### 3.4 IT delivery governance
Owns IT-specific delivery policy: acceptance gates, operational readiness, release approval, change windows, rollback readiness, risk acceptance and evidence requirements.

Consumes project/work-item references from Numou Project and repository/pipeline evidence from Numou Developer. It does not execute CI jobs or deploy software itself.

### 3.5 IT service-level management
Owns service-level objectives/agreements, service calendars, measurement policy, breach evaluation and service review records. It consumes telemetry/measurement data from external observability systems or future canonical capabilities; it does not become a metrics platform.

## 4. Aggregate and data ownership rules

- Every aggregate has one authoritative owner and one persistence boundary.
- Cross-context relationships use stable IDs and versioned contracts, not shared tables or ORM relationships.
- ITSM records reference Project work items, Developer repositories/builds/releases, Asset records, Workforce identities and Document artifacts by identifier.
- A reference does not imply ownership, lifecycle control or cascade deletion.
- Tenant scope is derived from trusted execution context and enforced in application and persistence boundaries.
- Actor, authorization decision and correlation context are established at the application boundary; caller-provided IDs are not proof of authority.
- Commands that cause external side effects require idempotency keys and durable outcome tracking.
- State changes that publish events use transactional outbox semantics. Consumers use inbox/deduplication semantics.
- Audit records capture actor, tenant, action, aggregate/version, timestamp, correlation and causation identifiers, and relevant decision rationale.
- Avoid storing secrets, credentials, access tokens or copied provider payloads as domain state.

## 5. Project extension usage

IT-specific work-item semantics may reference or extend Project through the published Project SPI. The Project aggregate remains neutral.

Examples of IT-owned semantics:
- incident remediation work;
- service improvement initiative;
- IT change implementation task;
- release readiness activity;
- architecture review action.

The IT record owns its domain state. The Project extension reference is a link, not a transfer of ownership. Removing a link must not delete either side.

Do not introduce an IT dependency on Project private implementation classes or tables. Verify that the Project SPI artifact is published and resolves from a clean external Maven consumer before adding a dependency.

## 6. Dependency direction

```text
                 Numou Foundation / trusted runtime context
                                  |
                                  v
                             numou-it
                    /          |          \
                   v           v           v
            numou-project  numou-developer  numou-asset
             contracts       contracts      contracts
                   \           |           /
                    \          v          /
                     optional Numou adapters
                 (Support, Workforce, Document,
                  Notification, Workflow, Finance)

No dependency from Project, Developer or shared capabilities back to numou-it.
No cross-repository database access.
```

Domain and application code must not depend on Quarkus, HTTP, SQL, brokers or provider SDKs. Those concerns belong in adapters.

## 7. Explicit non-goals

Numou IT is not:
- a generic project/task engine;
- a Git hosting or source-code management product;
- a developer portal, API catalog or CI/CD runner;
- a generic customer support platform;
- an asset/inventory master;
- an identity, authorization, document, notification, finance, budget or workflow engine;
- an observability/telemetry backend.

## 8. Readiness criteria before implementation

Before adding code for a bounded context:
1. Record user/business workflows and lifecycle states.
2. Identify the canonical owner of every referenced concept.
3. Define aggregate invariants, commands, queries and versioned events.
4. Define tenant and actor context, authorization rules and audit requirements.
5. Define idempotency, concurrency and outbox/inbox behavior.
6. Define migration and compatibility strategy.
7. Add domain tests before persistence/provider adapters.
8. Verify Quarkus 4.x and Java versions against the shared Numou platform rather than inventing a local platform BOM.
9. Demonstrate clean standalone build and composition in a consumer fixture.
