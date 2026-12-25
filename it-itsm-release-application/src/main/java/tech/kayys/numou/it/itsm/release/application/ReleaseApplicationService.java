package tech.kayys.numou.it.itsm.release.application;
import tech.kayys.numou.it.itsm.application.*;
import tech.kayys.numou.it.itsm.release.*;
import java.time.Clock;
import java.util.*;
import java.security.MessageDigest;
import static tech.kayys.numou.it.itsm.application.ApplicationPorts.*;
import static tech.kayys.numou.it.itsm.release.application.ReleasePorts.*;
public final class ReleaseApplicationService {
 private final Repository repository; private final Authorization authorization; private final GovernanceReferences references;
 private final EvidencePolicy policy; private final UnitOfWork unit; private final Idempotency idempotency; private final Audit audit; private final Events events; private final Clock clock;
 public ReleaseApplicationService(Repository repository,Authorization authorization,GovernanceReferences references,EvidencePolicy policy,UnitOfWork unit,Idempotency idempotency,Audit audit,Events events,Clock clock){
  this.repository=Objects.requireNonNull(repository);this.authorization=Objects.requireNonNull(authorization);this.references=Objects.requireNonNull(references);
  this.policy=Objects.requireNonNull(policy);this.unit=Objects.requireNonNull(unit);this.idempotency=Objects.requireNonNull(idempotency);this.audit=Objects.requireNonNull(audit);this.events=Objects.requireNonNull(events);this.clock=Objects.requireNonNull(clock);
 }
 public ReleaseReadiness propose(ExecutionContext c,ReleaseCommands.Propose cmd){
  key(cmd.idempotencyKey());authorization.require(c,"itsm.release.propose",cmd.serviceId());
  return idempotency.execute(c.tenantId(),"itsm.release.propose",cmd.idempotencyKey(),fp(cmd),ReleaseReadiness.class,()->unit.execute(()->{
   references.requireActiveService(c.tenantId(),cmd.serviceId());references.requireApprovedChange(c.tenantId(),cmd.changeId());
   var r=ReleaseReadiness.propose(UUID.randomUUID(),c.tenantId(),cmd.serviceId(),cmd.changeId(),c.actorId(),cmd.releaseKey(),cmd.version(),cmd.rationale(),clock.instant());
   repository.save(r,-1);record(c,r,"RELEASE_PROPOSED");return r;
  }));
 }
 public ReleaseReadiness addEvidence(ExecutionContext c,ReleaseCommands.Evidence cmd){
  return mutate(c,cmd.releaseId(),cmd.expectedVersion(),"itsm.release.evidence",cmd.idempotencyKey(),cmd,r->r.addEvidence(new ReleaseEvidence(UUID.randomUUID(),c.tenantId(),cmd.type(),cmd.sourceSystem(),cmd.reference(),cmd.evidenceVersion(),cmd.digest(),clock.instant(),c.actorId())),"RELEASE_EVIDENCE_RECORDED");
 }
 public ReleaseReadiness requestReview(ExecutionContext c,ReleaseCommands.Change cmd){
  return mutate(c,cmd.releaseId(),cmd.expectedVersion(),"itsm.release.review",cmd.idempotencyKey(),cmd,ReleaseReadiness::requestReview,"RELEASE_REVIEW_REQUESTED");
 }
 public ReleaseReadiness approve(ExecutionContext c,ReleaseCommands.Change cmd){
  return mutate(c,cmd.releaseId(),cmd.expectedVersion(),"itsm.release.approve",cmd.idempotencyKey(),cmd,r->{authorization.require(c,"itsm.release.approve",r.serviceId());r.approve(c.actorId(),clock.instant(),cmd.reason(),policy.requiredEvidence(c.tenantId(),r.serviceId()));},"RELEASE_APPROVED");
 }
 public ReleaseReadiness reject(ExecutionContext c,ReleaseCommands.Change cmd){
  return mutate(c,cmd.releaseId(),cmd.expectedVersion(),"itsm.release.reject",cmd.idempotencyKey(),cmd,r->{authorization.require(c,"itsm.release.reject",r.serviceId());r.reject(c.actorId(),clock.instant(),cmd.reason());},"RELEASE_REJECTED");
 }
 public ReleaseReadiness acceptOperationally(ExecutionContext c,ReleaseCommands.Change cmd){
  return mutate(c,cmd.releaseId(),cmd.expectedVersion(),"itsm.release.accept",cmd.idempotencyKey(),cmd,r->{authorization.require(c,"itsm.release.operational-accept",r.serviceId());r.acceptOperationally(c.actorId(),clock.instant(),cmd.reason());},"RELEASE_OPERATIONALLY_ACCEPTED");
 }
 private ReleaseReadiness mutate(ExecutionContext c,UUID id,long expected,String op,String key,Object command,java.util.function.Consumer<ReleaseReadiness> action,String event){
  key(key);return idempotency.execute(c.tenantId(),op,key,fp(command),ReleaseReadiness.class,()->unit.execute(()->{
   var r=repository.find(c.tenantId(),id).orElseThrow(()->new IllegalArgumentException("Release not found"));authorization.require(c,op,r.serviceId());
   if(r.version()!=expected)throw new IllegalStateException("Release version conflict");action.accept(r);repository.save(r,expected);record(c,r,event);return r;
  }));
 }
 private void record(ExecutionContext c,ReleaseReadiness r,String type){audit.record(new AuditRecord(c.tenantId(),c.actorId(),type,r.id().toString(),r.version(),c.correlationId()));events.append(List.of(new DomainEvent(c.tenantId(),type,r.id().toString(),r.version(),c.correlationId())));}
 private static void key(String k){if(k==null||k.isBlank())throw new IllegalArgumentException("idempotencyKey is required");}
 private static String fp(Object o){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(o.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
}