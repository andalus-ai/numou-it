package tech.kayys.numou.it.itsm.problem.application;

import tech.kayys.numou.it.itsm.application.*;
import tech.kayys.numou.it.itsm.problem.Problem;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import static tech.kayys.numou.it.itsm.application.ApplicationPorts.*;
import static tech.kayys.numou.it.itsm.problem.application.ProblemPorts.*;

public final class ProblemApplicationService {
    private static final String CREATE = "itsm.problem.open";
    private final Repository repository; private final Authorization authorization;
    private final IncidentReferences incidents; private final UnitOfWork unitOfWork;
    private final Idempotency idempotency; private final Audit audit; private final Events events; private final Clock clock;

    public ProblemApplicationService(Repository repository, Authorization authorization, IncidentReferences incidents,
            UnitOfWork unitOfWork, Idempotency idempotency, Audit audit, Events events, Clock clock) {
        this.repository=Objects.requireNonNull(repository); this.authorization=Objects.requireNonNull(authorization);
        this.incidents=Objects.requireNonNull(incidents); this.unitOfWork=Objects.requireNonNull(unitOfWork);
        this.idempotency=Objects.requireNonNull(idempotency); this.audit=Objects.requireNonNull(audit);
        this.events=Objects.requireNonNull(events); this.clock=Objects.requireNonNull(clock);
    }
    public Problem open(ExecutionContext c, ProblemCommands.Open cmd) {
        Objects.requireNonNull(c); Objects.requireNonNull(cmd); authorization.requireCreate(c);
        return idempotency.execute(c.tenantId(), CREATE, cmd.idempotencyKey(), fingerprint(cmd), Problem.class,
            () -> unitOfWork.execute(() -> {
                Problem p=Problem.open(UUID.randomUUID(), c.tenantId(), c.actorId(), cmd.rationale(), clock.instant());
                record(c,p,"PROBLEM_OPENED"); repository.save(p,-1); return p;
            }));
    }
    public Problem linkIncident(ExecutionContext c, ProblemCommands.LinkIncident cmd) {
        return mutate(c, cmd.problemId(), cmd.expectedVersion(), "itsm.problem.link-incident", cmd.idempotencyKey(), cmd,
            p -> { incidents.requireVisible(c.tenantId(), cmd.incidentId()); p.linkIncident(cmd.incidentId()); }, "PROBLEM_INCIDENT_LINKED");
    }
    public Problem startInvestigation(ExecutionContext c, ProblemCommands.Transition cmd) {
        return mutate(c,cmd.problemId(),cmd.expectedVersion(),"itsm.problem.investigate",cmd.idempotencyKey(),cmd,Problem::startInvestigation,"PROBLEM_INVESTIGATION_STARTED");
    }
    public Problem documentRootCause(ExecutionContext c, ProblemCommands.Mutate cmd) {
        return mutate(c,cmd.problemId(),cmd.expectedVersion(),"itsm.problem.root-cause",cmd.idempotencyKey(),cmd,p->p.documentRootCause(cmd.value()),"PROBLEM_ROOT_CAUSE_DOCUMENTED");
    }
    public Problem documentWorkaround(ExecutionContext c, ProblemCommands.Mutate cmd) {
        return mutate(c,cmd.problemId(),cmd.expectedVersion(),"itsm.problem.workaround",cmd.idempotencyKey(),cmd,p->p.documentWorkaround(cmd.value()),"PROBLEM_WORKAROUND_DOCUMENTED");
    }
    public Problem markKnownError(ExecutionContext c, ProblemCommands.Transition cmd) {
        return mutate(c,cmd.problemId(),cmd.expectedVersion(),"itsm.problem.known-error",cmd.idempotencyKey(),cmd,Problem::markKnownError,"PROBLEM_MARKED_KNOWN_ERROR");
    }
    public Problem resolve(ExecutionContext c, ProblemCommands.Transition cmd) {
        return mutate(c,cmd.problemId(),cmd.expectedVersion(),"itsm.problem.resolve",cmd.idempotencyKey(),cmd,p->p.resolve(clock.instant()),"PROBLEM_RESOLVED");
    }
    public Problem close(ExecutionContext c, ProblemCommands.Transition cmd) {
        return mutate(c,cmd.problemId(),cmd.expectedVersion(),"itsm.problem.close",cmd.idempotencyKey(),cmd,p->p.close(clock.instant()),"PROBLEM_CLOSED");
    }
    private Problem mutate(ExecutionContext c, UUID id, long expected, String operation, String key, Object cmd,
            java.util.function.Consumer<Problem> action, String eventType) {
        Objects.requireNonNull(c); return idempotency.execute(c.tenantId(),operation,key,fingerprint(cmd),Problem.class,
            () -> unitOfWork.execute(() -> {
                Problem p=repository.find(c.tenantId(),id).orElseThrow(()->new IllegalArgumentException("Problem not found"));
                authorization.require(c,operation,p);
                if(p.version()!=expected) throw new IllegalStateException("Problem version conflict");
                action.accept(p); repository.save(p,expected); record(c,p,eventType); return p;
            }));
    }
    private void record(ExecutionContext c, Problem p, String action) {
        audit.record(new AuditRecord(c.tenantId(),c.actorId(),action,p.id().toString(),p.version(),c.correlationId()));
        events.append(List.of(new DomainEvent(c.tenantId(),action,p.id().toString(),p.version(),c.correlationId())));
    }
    private static String fingerprint(Object command) {
        try { return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(command.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch(java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}