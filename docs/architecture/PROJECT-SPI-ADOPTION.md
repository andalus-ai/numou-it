# Project SPI Adoption

Status: M02 consumer guidance

## Ownership

IT owns software-delivery semantics such as product backlog, epics, stories, defects, sprint execution, repositories, CI/CD, releases and deployments. Generic project identity, lifecycle, WBS/task lifecycle, milestones, dependencies, scheduling and portfolio remain owned by numou-project.

A sprint is normally an IT planning aggregate, not necessarily a generic Project work item. Keep sprint capacity, commitment and iteration lifecycle in IT; reference the Project and participating work items.

## Dependency

Consume the released numou-project-spi artifact through the Numou dependency/BOM policy. Do not pin an arbitrary Project version or introduce a dependency from Project back to IT.

~~~xml
<dependency>
    <groupId>tech.kayys.numou</groupId>
    <artifactId>numou-project-spi</artifactId>
    <version>${numou.project.version}</version>
</dependency>
~~~

The property above is illustrative; use the version property/BOM published by the selected Numou release train.

## Extension declaration

Implement tech.kayys.numou.project.spi.extension.ProjectExtension in an IT adapter module. Example:

~~~java
public final class ItProjectExtension implements ProjectExtension {
    @Override
    public ProjectExtensionDescriptor descriptor() {
        return new ProjectExtensionDescriptor("numou-it", "Numou IT", "1.0.0");
    }

    @Override
    public Collection<WorkItemTypeDescriptor> workItemTypes() {
        return List.of(
                new WorkItemTypeDescriptor(
                        "it.epic", "Epic",
                        "IT-owned grouping of related delivery work",
                        Set.of(WorkItemCapability.HIERARCHY)),
                new WorkItemTypeDescriptor(
                        "it.story", "Story",
                        "IT-owned user or engineering story",
                        Set.of(
                                WorkItemCapability.HIERARCHY,
                                WorkItemCapability.ASSIGNMENT,
                                WorkItemCapability.DEPENDENCIES)),
                new WorkItemTypeDescriptor(
                        "it.defect", "Defect",
                        "IT-owned software defect",
                        Set.of(
                                WorkItemCapability.ASSIGNMENT,
                                WorkItemCapability.DEPENDENCIES)));
    }
}
~~~

The extension descriptor is registration metadata only. IT remains authoritative for backlog fields, acceptance criteria, sprint membership, estimation, release associations and specialist workflow state.

## Cross-context references

Use ProjectReference and WorkItemReference at application/integration boundaries. Always propagate the tenant identifier and verify tenant ownership before resolving a project or work item. Do not persist a Project domain entity inside an IT aggregate.

## Events

Consume versioned generic Project lifecycle events where needed. Use event ID for idempotency and preserve tenant, correlation and causation metadata. Publish specialist IT events from IT's own bounded context (for example, sprint completed or release deployed). Event delivery must be backed by an outbox/inbox implementation before production reliance.

## ITSM ownership gate

Before implementing incident, problem, request or change-management features, inventory the existing Numou support, developer and any ITSM repositories. Do not create overlapping ITSM aggregates until ownership is confirmed.

## Not yet implemented by this guide

- Runtime extension discovery and duplicate type-key rejection.
- Concrete IT-to-Project event adapters.
- Project SPI dependency wiring in an IT Maven reactor.
- Outbox/inbox runtime implementation and contract integration tests.

These require source inventory and release-version alignment before code wiring.
