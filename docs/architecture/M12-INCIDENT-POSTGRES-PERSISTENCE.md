# M12 — Tenant-scoped incident PostgreSQL persistence

## Scope

M12 adds the first aggregate repository to the JDBC persistence adapter. It persists ITSM incident state only; it does not introduce HTTP APIs, a Quarkus application, broker delivery, or generic cross-domain repositories.

## Implementation

- `JdbcIncidentRepository` implements the incident-specific repository port.
- Every read is constrained by both `tenant_id` and `incident_id`.
- Updates include `tenant_id`, `incident_id` and expected `version` in the predicate. A non-single-row update raises an optimistic-lock exception.
- New aggregates must be version zero. Updates must advance exactly one version.
- `Incident.reconstitute` restores state without replaying lifecycle commands and validates required lifecycle timestamps and chronological ordering.
- Migration `V002__itsm_incident.sql` creates a tenant-qualified primary key, lifecycle constraints and tenant-scoped operational indexes.
- Repository operations require the active `JdbcTransactionContext`; they therefore participate in the same transaction as JDBC audit and outbox adapters.

## Transaction behavior

Application use cases own the unit of work. The repository does not acquire, commit or close a connection. A failed optimistic update throws before audit/outbox append completes; the outer unit of work must roll back all writes. The outbox dispatcher remains a separate post-commit concern.

## Ownership

Incident lifecycle and persistence belong to numou-it. Identity and tenant resolution remain trusted runtime responsibilities. ITSM continues to consume shared audit/event contracts and does not duplicate shared identity, budget, project, asset or developer-platform capabilities.

## Verification

- Added domain tests for reconstitution of a resolved incident and rejection of inconsistent persisted lifecycle timestamps.
- Maven tests and PostgreSQL/Testcontainers integration tests have not been run in this environment.
- Production readiness still requires migration wiring and integration tests for tenant isolation, stale writes, rollback across aggregate/audit/outbox, and database-driver compatibility.
