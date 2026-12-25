package tech.kayys.numou.it.itsm.sla.application;
import tech.kayys.numou.it.itsm.application.*;
import tech.kayys.numou.it.itsm.sla.*;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.*;
import static tech.kayys.numou.it.itsm.application.ApplicationPorts.*;
import static tech.kayys.numou.it.itsm.sla.application.SlaPorts.*;
public final class SlaApplicationService {
 private final Repository repository;private final PolicyCatalog policies;private final IncidentReferences incidents;private final Authorization authorization;
 private final BreachReporter breaches;private final UnitOfWork unit;private final Idempotency idempotency;private final Audit audit;private final Events events;private final Clock clock;
 public SlaApplicationService(Repository repository,PolicyCatalog policies,IncidentReferences incidents,Authorization authorization,BreachReporter breaches,UnitOfWork unit,Idempotency idempotency,Audit audit,Events events,Clock clock){
  this.repository=Objects.requireNonNull(repository);this.policies=Objects.requireNonNull(policies);this.incidents=Objects.requireNonNull(incidents);this.authorization=Objects.requireNonNull(authorization);this.breaches=Objects.requireNonNull(breaches);this.unit=Objects.requireNonNull(unit);this.idempotency=Objects.requireNonNull(idempotency);this.audit=Objects.requireNonNull(audit);this.events=Objects.requireNonNull(events);this.clock=Objects.requireNonNull(clock);
 }
 public SlaClock start(ExecutionContext c,SlaCommands.Start cmd){
  key(cmd.idempotencyKey());authorization.require(c,"itsm.sla.start",cmd.serviceId());
  return idempotency.execute(c.tenantId(),"itsm.sla.start",cmd.idempotencyKey(),fp(cmd),SlaClock.class,()->unit.execute(()->{
   incidents.requireIncidentForService(c.tenantId(),cmd.serviceId(),cmd.incidentId());var now=clock.instant();
   SlaPolicy policy=policies.requireEffectivePolicy(c.tenantId(),cmd.serviceId(),cmd.priority(),now);
   SlaClock s=SlaClock.start(UUID.randomUUID(),c.tenantId(),cmd.serviceId(),cmd.incidentId(),policy,cmd.priority(),now,policies.requireCalendar(c.tenantId(),cmd.serviceId()));
   repository.save(s,-1);record(c,s,"SLA_CLOCK_STARTED");return s;
  }));
 }
 public SlaClock recordResponse(ExecutionContext c,SlaCommands.Record cmd){return mutate(c,cmd,"itsm.sla.response",s->s.recordResponse(clock.instant()),"SLA_RESPONSE_RECORDED");}
 public SlaClock recordResolution(ExecutionContext c,SlaCommands.Record cmd){return mutate(c,cmd,"itsm.sla.resolution",s->s.recordResolution(clock.instant()),"SLA_RESOLUTION_RECORDED");}
 public SlaClock evaluate(ExecutionContext c,SlaCommands.Evaluate cmd){
  key(cmd.idempotencyKey());return idempotency.execute(c.tenantId(),"itsm.sla.evaluate",cmd.idempotencyKey(),fp(cmd),SlaClock.class,()->unit.execute(()->{
   SlaClock s=repository.find(c.tenantId(),cmd.clockId()).orElseThrow(()->new IllegalArgumentException("SLA clock not found"));
   authorization.require(c,"itsm.sla.evaluate",s.serviceId());Instant now=clock.instant();
   if(s.responseBreachedAt(now))breaches.report(c.tenantId(),s.incidentId(),s.policyId(),s.policyVersion(),"RESPONSE",now);
   if(s.resolutionBreachedAt(now))breaches.report(c.tenantId(),s.incidentId(),s.policyId(),s.policyVersion(),"RESOLUTION",now);
   record(c,s,"SLA_EVALUATED");return s;
  }));
 }
 private SlaClock mutate(ExecutionContext c,SlaCommands.Record cmd,String op,java.util.function.Consumer<SlaClock> action,String event){
  key(cmd.idempotencyKey());return idempotency.execute(c.tenantId(),op,cmd.idempotencyKey(),fp(cmd),SlaClock.class,()->unit.execute(()->{
   SlaClock s=repository.find(c.tenantId(),cmd.clockId()).orElseThrow(()->new IllegalArgumentException("SLA clock not found"));
   authorization.require(c,op,s.serviceId());if(s.version()!=cmd.expectedVersion())throw new IllegalStateException("SLA clock version conflict");
   action.accept(s);repository.save(s,cmd.expectedVersion());record(c,s,event);return s;
  }));
 }
 private void record(ExecutionContext c,SlaClock s,String type){audit.record(new AuditRecord(c.tenantId(),c.actorId(),type,s.id().toString(),s.version(),c.correlationId()));events.append(List.of(new DomainEvent(c.tenantId(),type,s.id().toString(),s.version(),c.correlationId())));}
 private static void key(String k){if(k==null||k.isBlank())throw new IllegalArgumentException("idempotencyKey is required");}
 private static String fp(Object value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
}