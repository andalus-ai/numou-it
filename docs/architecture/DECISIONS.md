# Numou IT Architecture Decisions

## ADR-IT-001 — IT owns ITSM domain policy, not generic support infrastructure

- Status: Accepted
- Date: 2026-12-25

### Context
Numou IT needs incident, problem, service-request and change workflows. Numou Support is the canonical owner of generic support cases and support channels.

### Decision
Numou IT owns IT-specific lifecycle semantics, classification, priority, impact, escalation, approvals, resolution and service-management policy. Numou Support may provide intake channels or generic support capabilities, but Numou IT remains authoritative for ITSM records and state transitions.

### Consequences
- Do not duplicate generic support inboxes, channels or case infrastructure.
- Define an explicit adapter or contract if Support creates or displays an ITSM record.
- Do not equate a generic support case with an incident, problem, service request or change.

## ADR-IT-002 — Numou Developer owns engineering platform integrations

- Status: Accepted
- Date: 2026-12-25

### Context
IT delivery governance needs repository, build, release and deployment evidence. Numou Developer already owns developer platform/workspace context, repository registration, API catalog, developer portal, engineering automation integration and normalized quality signals.

### Decision
Numou Developer owns provider integrations and developer-platform infrastructure. Numou IT owns IT governance decisions and records: release approval, operational readiness, change windows, risk acceptance and service impact. IT consumes versioned evidence contracts from Developer.

### Consequences
- No competing GitHub/GitLab/Bitbucket or CI/CD provider adapters in Numou IT.
- No duplicate repository catalog or developer portal.
- Keep IT policy independent from provider-specific payloads.

## ADR-IT-003 — Numou Project remains the generic work-management foundation

- Status: Accepted
- Date: 2026-12-25

### Context
IT workflows require remediation tasks, delivery work and project traceability, while Numou Project is intended to remain industry-neutral.

### Decision
Numou Project owns generic project and work-management primitives. Numou IT owns IT-specific records and policy, linked through published Project contracts and extension references. An ITSM record may link to one or more Project work items without owning their generic lifecycle.

### Consequences
- Never duplicate project/task/WBS aggregates in Numou IT.
- Never add IT-specific fields to Project aggregates.
- Removing a link does not cascade-delete either aggregate.
- Do not add a Project dependency until its public SPI artifact is published and externally resolvable.
