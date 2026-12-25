# M03 — IT and Project ownership audit

**Status:** source inventory and ownership baseline; no IT domain source migration performed.

## Current repository baseline

The current `main` tree has README, agent guidance and an existing domain-boundary document, but no IT domain/application/SPI implementation or IT project/task aggregates. There is therefore no source-level IT duplicate to consolidate in this milestone. Do not invent a second generic project-management model when IT capabilities are introduced.

## Ownership map

| Capability | Owner | Rule |
|---|---|---|
| Project identity/lifecycle, generic phases and milestones | Project | Consume Project public contracts |
| Generic tasks/work items, parent links, lifecycle and dependencies | Project | Extend through namespaced work-item types where suitable |
| Epics, stories, defects, backlog policy and estimation semantics | IT | Specialist aggregates may reference Project work items |
| Sprint/iteration planning and execution | IT | Keep sprint lifecycle and capacity semantics in IT |
| Source-control provider links, pull-request mapping and commit metadata | IT | Provider-neutral ports and provider adapters |
| CI/CD pipeline integration, build and deployment records | IT | IT owns delivery domain semantics |
| Release trains, deployment approvals and technical debt | IT | Specialist capabilities |
| Identity, workforce, documents, notification and workflow | Existing Numou owners | Integrate; do not duplicate |

## Design constraints

1. Consume Project SPI/public contracts; never add a Project -> IT dependency.
2. Use namespaced keys such as `it.epic`, `it.story` and `it.defect` only where the item genuinely participates in generic Project work-item lifecycle.
3. Keep sprint/iteration as an IT planning aggregate unless a neutral planning contract is explicitly agreed.
4. Do not model commits, pull requests, builds, deployments or releases as generic Project tasks merely to reuse CRUD APIs.
5. Keep provider APIs behind adapters; persist provider IDs/URLs as external references, not provider SDK objects.
6. Reuse Numou Identity, Workforce, Document, Notification, Workflow, Developer and Support contracts where they own the capability.
7. Audit ITSM ownership against Numou Support and Developer before introducing incident, request, change or problem management.
8. Apply tenant isolation, idempotency, audit/outbox, versioned events and correlation/causation metadata.

## First implementation gates

- Establish module catalog entries and ownership before adding domain code.
- Add domain/application modules only for confirmed IT capabilities.
- Add the Project SPI dependency only after artifact publication and external resolution are verified.
- Add contract tests for Project references and version compatibility.
- Verify Quarkus 4.x / Java compatibility in CI.
