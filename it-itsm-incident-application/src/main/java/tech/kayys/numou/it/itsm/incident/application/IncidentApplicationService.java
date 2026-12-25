package tech.kayys.numou.it.itsm.incident.application;

import tech.kayys.numou.it.itsm.incident.Incident;
import tech.kayys.numou.it.itsm.incident.IncidentId;
import tech.kayys.numou.it.itsm.incident.IncidentPriorityPolicy;
import tech.kayys.numou.it.itsm.application.ApplicationPorts;
import tech.kayys.numou.it.itsm.application.ExecutionContext;

import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static tech.kayys.numou.it.itsm.incident.application.IncidentApplicationPorts.*;

/**
 * Framework-neutral incident use cases. Runtime adapters provide trusted context,
 * persistence, authorization, transaction and outbox implementations.
 */
public final class IncidentApplicationService {
    public static final String CREATE = "itsm.incident.create";
    public static final String ACKNOWLEDGE = "itsm.incident.acknowledge";
    public static final String ASSIGN = "itsm.incident.assign";

    private final Repository repository;
    private final Authorization authorization;
    private final AssigneePolicy assigneePolicy;
    private final ApplicationPorts.UnitOfWork unitOfWork;
    private final ApplicationPorts.Idempotency idempotency;
    private final ApplicationPorts.Audit audit;
    private final ApplicationPorts.Events events;
    private final IncidentPriorityPolicy priorityPolicy;
    private final Clock clock;

    public IncidentApplicationService(Repository repository, Authorization authorization,
                                      IncidentApplicationPorts.AssigneePolicy assigneePolicy, ApplicationPorts.UnitOfWork unitOfWork,
                                      ApplicationPorts.Idempotency idempotency, ApplicationPorts.Audit audit, ApplicationPorts.Events events,
                                      IncidentPriorityPolicy priorityPolicy, Clock clock) {
        this.repository = Objects.requireNonNull(repository);
        this.authorization = Objects.requireNonNull(authorization);
        this.assigneePolicy = Objects.requireNonNull(assigneePolicy);
        this.unitOfWork = Objects.requireNonNull(unitOfWork);
        this.idempotency = Objects.requireNonNull(idempotency);
        this.audit = Objects.requireNonNull(audit);
        this.events = Objects.requireNonNull(events);
        this.priorityPolicy = Objects.requireNonNull(priorityPolicy);
        this.clock = Objects.requireNonNull(clock);
    }

    public Incident register(ExecutionContext context, IncidentCommands.Register command) {
        Objects.requireNonNull(context);
        Objects.requireNonNull(command);
        authorization.requireCreate(context);
        return idempotency.execute(context.tenantId(), CREATE, command.idempotencyKey(),
                fingerprint(command), Incident.class, () -> unitOfWork.execute(() -> {
                    Incident incident = Incident.register(IncidentId.newId(), context.tenantId(),
                            context.actorId(), command.title(), command.description(),
                            command.category(), command.impact(), command.urgency(),
                            priorityPolicy, clock.instant());
                    repository.save(incident, -1);
                    audit.record(new ApplicationPorts.AuditRecord(context.tenantId(), context.actorId(), "INCIDENT_REGISTERED",
                            incident.id().value().toString(), incident.version(), context.correlationId()));
                    events.append(List.of(event(context, "IncidentRegistered", incident)));
                    return incident;
                }));
    }

    public Incident acknowledge(ExecutionContext context, IncidentCommands.Acknowledge command) {
        Objects.requireNonNull(context);
        Objects.requireNonNull(command);
        return idempotency.execute(context.tenantId(), ACKNOWLEDGE, command.idempotencyKey(),
                fingerprint(command), Incident.class, () -> unitOfWork.execute(() -> {
                    Incident incident = load(context, command.incidentId());
                    authorization.require(context, ACKNOWLEDGE, incident);
                    requireExpectedVersion(incident, command.expectedVersion());
                    incident.acknowledge(context.actorId(), clock.instant());
                    repository.save(incident, command.expectedVersion());
                    audit.record(new ApplicationPorts.AuditRecord(context.tenantId(), context.actorId(), "INCIDENT_ACKNOWLEDGED",
                            incident.id().value().toString(), incident.version(), context.correlationId()));
                    events.append(List.of(event(context, "IncidentAcknowledged", incident)));
                    return incident;
                }));
    }

    public Incident assign(ExecutionContext context, IncidentCommands.Assign command) {
        Objects.requireNonNull(context);
        Objects.requireNonNull(command);
        return idempotency.execute(context.tenantId(), ASSIGN, command.idempotencyKey(),
                fingerprint(command), Incident.class, () -> unitOfWork.execute(() -> {
                    Incident incident = load(context, command.incidentId());
                    authorization.require(context, ASSIGN, incident);
                    requireExpectedVersion(incident, command.expectedVersion());
                    assigneePolicy.requireAssignable(context.tenantId(), command.assigneeId());
                    incident.assign(context.actorId(), command.assigneeId());
                    repository.save(incident, command.expectedVersion());
                    audit.record(new ApplicationPorts.AuditRecord(context.tenantId(), context.actorId(), "INCIDENT_ASSIGNED",
                            incident.id().value().toString(), incident.version(), context.correlationId()));
                    events.append(List.of(event(context, "IncidentAssigned", incident)));
                    return incident;
                }));
    }

    private static String fingerprint(Object command) {
        try {
            byte[] digest = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(command.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", impossible);
        }
    }

    private Incident load(ExecutionContext context, UUID id) {
        return repository.find(context.tenantId(), IncidentId.of(id))
                .orElseThrow(() -> new IncidentApplicationException("Incident not found"));
    }

    private static void requireExpectedVersion(Incident incident, long expectedVersion) {
        if (incident.version() != expectedVersion) {
            throw new IncidentApplicationException("Incident version conflict");
        }
    }

    private static ApplicationPorts.DomainEvent event(ExecutionContext context, String type, Incident incident) {
        return new ApplicationPorts.DomainEvent(context.tenantId(), type, incident.id().value().toString(),
                incident.version(), context.correlationId());
    }
}
