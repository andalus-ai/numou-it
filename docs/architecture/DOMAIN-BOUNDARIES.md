# IT Domain Boundaries

Status: initial architecture baseline
Relationship: `numou-it` extends neutral `numou-project`.

## Purpose

Provide reusable IT and software-delivery capabilities without turning `numou-project` into an IT-specific project-management product.

## Initial capability ownership

### Owned by numou-it

- Product and engineering backlogs, epics, stories, defects and technical work-item semantics.
- Sprint and iteration planning/execution, agile board policies and delivery metrics.
- Requirements traceability and technical acceptance workflows.
- Source-control repository references and provider adapters.
- Build/CI/CD pipeline references, deployment orchestration and environment promotion.
- Software versioning, release planning and release evidence.
- Technical debt and architecture decision records.
- IT service workflows (incident, problem, request and change) only where no dedicated Numou repository is the authoritative owner.

### Consumed from numou-project

- Project identity, lifecycle and membership references.
- Generic WBS and work-item/task lifecycle contracts.
- Generic milestones, dependencies, schedules and baselines.
- Generic project risks, issues, portfolio and reporting contracts.

### Reuse from other Numou contexts

- Identity and access policy from the owning identity/security modules.
- Documents and artifacts from `numou-document`.
- Workforce assignments from `numou-workforce`.
- Finance and billing from `numou-finance`.
- Notifications from `numou-notification`.
- Workflow orchestration from the owning workflow module.

## ITSM boundary decision

Do not assume that all ITSM functionality belongs permanently in this repository. Before implementing substantial ITSM features, check whether a dedicated Numou ITSM/service-management repository or capability already exists. If one does, this repository should integrate with it instead of duplicating it.

## Dependency direction

```text
numou-it ───────> numou-project public contracts
     ├──────────> Numou Foundation
     └──────────> optional Numou capability contracts/adapters
```

There must be no dependency from `numou-project` to `numou-it`.

## Module decomposition guidance

Keep the repository modular. Candidate capability boundaries (not a mandate to create all modules immediately):
- it-backlog
- it-agile
- it-requirements
- it-source-control
- it-ci-cd
- it-release
- it-deployment
- it-architecture
- it-service-management (only after ownership audit)

Create a module only when it has a coherent domain responsibility, public contract, tests and independent composition value. Avoid a single large IT domain module and avoid thin modules that merely rename another owner's capability.

## First implementation gates

1. Inventory current source, dependencies, migrations, APIs and tests.
2. Confirm the repository's existing README and intended scope.
3. Identify any overlap with existing Numou repositories, especially developer, support, notification, security and workflow.
4. Define Project extension contracts before implementing IT work-item persistence.
5. Establish tenant-aware IDs, audit metadata and idempotent integration.
6. Verify Quarkus 4.x / Java compatibility against Numou Foundation.

## Acceptance criteria

- IT capabilities can be installed without changing Project Core.
- Generic project/task state is not duplicated.
- Provider integrations are replaceable through adapters.
- Each capability has a clear owner and versioned contracts.
- Standalone and modular composition are both supported where justified.
