# M11 — Incident application-kernel adoption

## Problem

The incident application originally declared its own execution context, unit-of-work, idempotency, audit and event contracts. The ITSM application kernel already owns these cross-capability application concerns, so retaining both definitions created duplicate contracts and prevented incident use cases from directly composing with the shared JDBC transaction, audit and outbox adapters.

## Changes

- Incident application now uses the kernel ExecutionContext.
- Incident application uses the kernel UnitOfWork, Idempotency, Audit and Events contracts.
- Incident audit records and events use the shared kernel record types.
- Incident-specific repository, authorization and assignee-policy ports remain local because they express incident application needs.
- Removed the duplicate incident ExecutionContext and duplicate shared infrastructure port definitions.
- Added the application-kernel module as an explicit incident application dependency.

## Boundaries

The incident domain remains independent of persistence, runtime and shared application infrastructure. Incident authorization and assignee eligibility remain ports; tenant and actor identity still must come from trusted runtime authentication. The JDBC adapters can now implement the same unit-of-work, audit and event contracts used by Incident.

## Verification and remaining work

- Source changes were checked against the existing kernel contracts.
- Maven compilation and tests have not been run in this environment.
- Next: add focused incident application tests for tenant isolation, authorization, idempotency, optimistic concurrency and rollback.
- Then implement the tenant-qualified JDBC incident repository and Testcontainers migration/transaction tests.
