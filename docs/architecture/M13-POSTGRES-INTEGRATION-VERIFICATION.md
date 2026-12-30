# M13 — PostgreSQL incident integration verification

Status: integration tests authored; execution is pending a Docker-enabled Maven environment.

## Scope
- Apply V001 and V002 through Flyway against PostgreSQL 16.
- Verify incident, audit and outbox table creation.
- Verify tenant-qualified incident lookup.
- Verify optimistic locking rejects stale expected versions.
- Verify exceptions roll back incident, audit and outbox writes together.

## Design
Tests use Testcontainers and exercise the production JDBC unit of work, transaction context, incident repository and append adapters. PostgreSQL, Flyway and Testcontainers dependencies are test-scoped; production adapter APIs remain JDBC-only.

## Verification
- Source and migration contracts inspected against main.
- Tests authored but not executed in this environment.
- Docker-enabled CI must run the persistence module tests before this milestone is considered verified.
- Follow-up: concurrent two-connection updates, migration compatibility fixtures and malformed persisted-row coverage.
