# M08 — Release and Operational Readiness Governance

Numou IT owns release approval, risk acceptance, readiness gates, rollback readiness and operational acceptance. Numou Developer owns repository, build, test, security-scan and deployment-provider integrations. IT stores immutable evidence references and provenance, not provider payloads or raw build artifacts.

## Initial model
- A release readiness record references one IT service and one approved ITSM change.
- Evidence references include source system, external reference, source version, optional digest, observation time and recording actor.
- Evidence categories are provider-neutral: build, test, security, deployment, rollback plan, change approval, service impact, operations runbook and monitoring.
- Tenant mismatch and duplicate evidence references are rejected.
- Review decisions require an actor distinct from the proposer.
- Approval evaluates mandatory evidence types supplied by a policy port.
- Operational acceptance requires prior approval.

## Boundaries
- Service and change references are validated through public contracts/adapters.
- Evidence is consumed from Numou Developer's normalized contracts; no provider SDKs are added here.
- IT records governance outcomes but does not execute deployment or rollback.
- Audit and event append must share the aggregate transaction through the application unit of work.

## Production follow-up
Append-only decision history, evidence revocation/supersession, source signature verification, persistence uniqueness constraints, policy-version capture, and tests for tenant isolation, authorization, idempotency, concurrency and rollback remain required.