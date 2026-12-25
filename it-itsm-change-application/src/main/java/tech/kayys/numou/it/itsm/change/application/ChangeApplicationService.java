package tech.kayys.numou.it.itsm.change.application;

import tech.kayys.numou.it.itsm.application.*;
import tech.kayys.numou.it.itsm.change.*;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import static tech.kayys.numou.it.itsm.application.ApplicationPorts.*;
import static tech.kayys.numou.it.itsm.change.application.ChangePorts.*;

public final class ChangeApplicationService {
    private final Repository repository; private final Authorization authorization; private final ProblemReferences problems;
    private final ChangeWindowPolicy windows; private final ApprovalPolicy approvals; private final UnitOfWork unitOfWork;
    private final Idempotency idempotency; private final Audit audit; private final Events events; private final Clock clock;
    public ChangeApplicationService(Repository repository, Authorization authorization, ProblemReferences problems,
            ChangeWindowPolicy windows, ApprovalPolicy approvals, UnitOfWork unitOfWork, Idempotency idempotency,
            Audit audit, Events events, Clock clock) {
        this.repository=Objects.requireNonNull(repository); this.authorization=Objects.requireNonNull(authorization);
        this.problems=Objects.requireNonNull(problems); this.windows=Objects.requireNonNull(windows); this.approvals=Objects.requireNonNull(approvals);
        this.unitOfWork=Objects.requireNonNull(unitOfWork); this.idempotency=Objects.requireNonNull(idempotency);
        this.audit=Objects.requireNonNull(audit); this.events=Objects.requireNonNull(events); this.clock=Objects.requireNonNull(clock);
    }
    public Change propose(ExecutionContext c, ChangeCommands.Propose cmd) {
        Objects.requireNonNull(c); Objects.requireNonNull(cmd);
        if(cmd.rationale()==null||cmd.rationale().isBlank()||cmd.idempotencyKey()==null||cmd.idempotencyKey().isBlank()) throw new IllegalArgumentException("rationale and idempotencyKey are required");
        authorization.requireCreate(c);
        return idempotency.execute(c.tenantId(),"itsm.change.propose",cmd.idempotencyKey(),fingerprint(cmd),Change.class,()->unitOfWork.execute(()->{
            Change x=Change.propose(UUID.randomUUID(),c.tenantId(),c.actorId(),cmd.rationale(),clock.instant());
            repository.save(x,-1); record(c,x,"CHANGE_PROPOSED"); return x;
        }));
    }
    public Change assess(ExecutionContext c, ChangeCommands.Assess cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.assess",cmd.key(),cmd,x->x.assess(cmd.risk(),cmd.impact()),"CHANGE_ASSESSED");
    }
    public Change linkProblem(ExecutionContext c, ChangeCommands.LinkProblem cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.link-problem",cmd.key(),cmd,x->{problems.requireVisible(c.tenantId(),cmd.problemId());x.linkProblem(cmd.problemId());},"CHANGE_PROBLEM_LINKED");
    }
    public Change requestApproval(ExecutionContext c, ChangeCommands.Transition cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.request-approval",cmd.key(),cmd,Change::requestApproval,"CHANGE_APPROVAL_REQUESTED");
    }
    public Change approve(ExecutionContext c, ChangeCommands.Transition cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.approve",cmd.key(),cmd,x->{approvals.requireCanApprove(c.tenantId(),x.proposerId(),c.actorId(),x);x.approve(c.actorId(),clock.instant());},"CHANGE_APPROVED");
    }
    public Change reject(ExecutionContext c, ChangeCommands.Decide cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.reject",cmd.key(),cmd,x->{approvals.requireCanApprove(c.tenantId(),x.proposerId(),c.actorId(),x);x.reject(c.actorId(),clock.instant());},"CHANGE_REJECTED");
    }
    public Change schedule(ExecutionContext c, ChangeCommands.Schedule cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.schedule",cmd.key(),cmd,x->{windows.requireAvailable(c.tenantId(),x.id(),cmd.start(),cmd.end());x.schedule(cmd.start(),cmd.end());},"CHANGE_SCHEDULED");
    }
    public Change startImplementation(ExecutionContext c, ChangeCommands.Transition cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.start",cmd.key(),cmd,x->x.startImplementation(clock.instant()),"CHANGE_IMPLEMENTATION_STARTED");
    }
    public Change recordImplementation(ExecutionContext c, ChangeCommands.Evidence cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.evidence",cmd.key(),cmd,x->x.recordImplementation(cmd.evidenceRef()),"CHANGE_IMPLEMENTATION_RECORDED");
    }
    public Change review(ExecutionContext c, ChangeCommands.Review cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.review",cmd.key(),cmd,x->x.review(cmd.outcome(),clock.instant()),"CHANGE_REVIEWED");
    }
    public Change cancel(ExecutionContext c, ChangeCommands.Transition cmd) {
        return mutate(c,cmd.id(),cmd.version(),"itsm.change.cancel",cmd.key(),cmd,Change::cancel,"CHANGE_CANCELLED");
    }
    private Change mutate(ExecutionContext c,UUID id,long expected,String op,String key,Object cmd,java.util.function.Consumer<Change> action,String type) {
        Objects.requireNonNull(c);
        return idempotency.execute(c.tenantId(),op,key,fingerprint(cmd),Change.class,()->unitOfWork.execute(()->{
            Change x=repository.find(c.tenantId(),id).orElseThrow(()->new IllegalArgumentException("Change not found"));
            authorization.require(c,op,x); if(x.version()!=expected) throw new IllegalStateException("Change version conflict");
            action.accept(x); repository.save(x,expected); record(c,x,type); return x;
        }));
    }
    private void record(ExecutionContext c,Change x,String type) {
        audit.record(new AuditRecord(c.tenantId(),c.actorId(),type,x.id().toString(),x.version(),c.correlationId()));
        events.append(List.of(new DomainEvent(c.tenantId(),type,x.id().toString(),x.version(),c.correlationId())));
    }
    private static String fingerprint(Object command) {
        try{return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(command.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)));}
        catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
}