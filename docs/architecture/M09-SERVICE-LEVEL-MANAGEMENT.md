# M09 — Service-Level Management

## Ownership
Numou IT owns SLA/SLO policy, service-level target calculation, breach evaluation and auditable service-level outcomes. Observability systems own raw telemetry and time-series storage. Numou Developer owns provider-specific telemetry integrations where they are engineering-platform integrations.

## Initial domain
- Versioned SLA policy is scoped to a tenant and service, has an effective interval and priority-specific response/resolution targets.
- Business calendars use an explicit IANA time zone, weekly opening hours and local-date holidays.
- Business-time calculations skip closed periods, weekends and holidays; deadlines are calculated in the calendar's zone and represented as instants.
- SLA clocks snapshot policy identity/version and computed deadlines at start, so later policy changes do not rewrite historical commitments.
- Response and resolution are recorded independently; breach evaluation is deterministic against the stored deadline.

## Application boundary
- Resolve incident-to-service association and effective policy/calendar through ports.
- Tenant-scoped repository, authorization, idempotency, optimistic concurrency, audit and event ports.
- Breach reporting is an adapter port and must deduplicate by tenant, clock, breach type and policy version.
- No raw telemetry ingestion, storage, dashboards or provider SDKs belong in this module.

## Production follow-up
- Add pause/suspension intervals and exclusions (for example, customer-wait states) with explicit policy semantics.
- Add availability SLO windows and measurement aggregation from normalized observations.
- Add calendar exception overrides, split shifts and overnight support windows.
- Add property-based tests for DST transitions, leap days, boundary instants and long ranges.
- Add append-only policy revisions and persist the exact policy/calendar snapshot used by each clock.
- Add application tests for authorization, tenant isolation, idempotency, concurrency, breach deduplication and transaction rollback.
