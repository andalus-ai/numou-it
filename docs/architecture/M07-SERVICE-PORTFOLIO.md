# M07 — Service Portfolio and Configuration Relationships

## Ownership

Numou IT owns IT service semantics, service offerings, service ownership references, service criticality, configuration relationship metadata and impact analysis.

- Numou Asset remains authoritative for asset/CI identity, lifecycle and inventory attributes.
- Numou Workforce remains authoritative for people and organizational identities referenced as service owners.
- Numou IT stores stable, tenant-scoped references and source versions only.
- External references never imply cascade deletion or shared persistence.

## Model

- `ItService`: IT service identity, owner reference, criticality and lifecycle.
- `ServiceOffering`: a published option associated with one service.
- `ConfigurationNodeRef`: typed reference to an IT service, Asset record or external configuration item.
- `ConfigurationRelationship`: tenant-scoped, versioned and effective-dated relationship metadata.
- `ServiceImpactAnalyzer`: bounded traversal over a tenant-scoped relationship snapshot.

## Relationship semantics

`DEPENDS_ON`, `HOSTED_ON` and `CONNECTS_TO` are traversed from the changed target toward dependent source nodes. `SUPPORTS` is descriptive and is not traversed as an impact dependency by default.

Relationship adapters must validate both endpoints against their authoritative source, tenant, and expected source version before persisting. The domain does not query another repository's database.

## Safety and scalability

- The application obtains a tenant-scoped relationship snapshot from a port; it never performs cross-repository joins.
- Impact traversal requires a bounded depth (1–32), tracks visited nodes, and reports cycles and depth truncation.
- Production adapters should page or bound relationship snapshots and may evolve to indexed graph traversal without changing domain contracts.
- Effective-time filtering belongs in the adapter snapshot query; the relationship model exposes `activeAt` for deterministic policy checks.

## Not included

- Asset inventory, discovery, ownership lifecycle or configuration master data.
- SLO/SLA measurement, telemetry storage or service-level breach evaluation.
- Automated topology discovery or infrastructure remediation.
- Full CMDB user interface or provider-specific integrations.
