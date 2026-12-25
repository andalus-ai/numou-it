# Agent Guidance

## Purpose

`numou-it` owns IT and software-delivery domain capabilities. It is an industry extension of the neutral `numou-project` foundation, not a second generic project-management implementation.

## Required architecture rules

- Read `docs/architecture/DOMAIN-BOUNDARIES.md` before changing domain models or dependencies.
- Read the Numou capability catalog and reuse existing Numou modules before creating new abstractions.
- Keep generic project lifecycle, tasks, WBS, milestones, dependencies, scheduling and portfolio in `numou-project`.
- Keep IT-specific backlog semantics, sprint execution, source-control integration, CI/CD, releases, deployments and technical delivery workflows here.
- Do not make Project depend on IT; dependency direction is IT -> Project public contracts.
- Do not duplicate Finance, Workforce, Document, Asset, Identity, Security, Notification or Workflow capabilities.
- Keep provider-specific integrations behind adapters.
- Preserve tenant isolation, idempotency, auditability and versioned contracts.
- Follow the Quarkus 4.x and Java baseline defined by Numou Foundation; do not independently pin framework versions without an approved compatibility reason.
- Do not move or delete existing code or migrations without an evidence-based ownership and migration plan.

## Working procedure

1. Inspect existing modules and catalog entries before adding a module.
2. Identify the bounded context and authoritative owner.
3. Add or update tests with every behavior change.
4. Update module catalog, architecture docs and dependency evidence.
5. Verify standalone and supported modular composition builds.
