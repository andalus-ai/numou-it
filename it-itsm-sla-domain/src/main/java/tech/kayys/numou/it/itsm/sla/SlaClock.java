package tech.kayys.numou.it.itsm.sla;
import java.time.*;
import java.util.*;
/** Incident SLA clock with immutable policy identity/version snapshot. */
public final class SlaClock {
 private final UUID id,tenantId,serviceId,incidentId,policyId; private final long policyVersion;
 private final String priority; private final Instant startedAt,responseDueAt,resolutionDueAt;
 private Instant respondedAt,resolvedAt; private long version;
 private SlaClock(UUID id,UUID tenant,UUID service,UUID incident,SlaPolicy policy,String priority,Instant start,BusinessCalendar calendar){
  this.id=Objects.requireNonNull(id);tenantId=Objects.requireNonNull(tenant);serviceId=Objects.requireNonNull(service);incidentId=Objects.requireNonNull(incident);
  if(!tenant.equals(policy.tenantId())||!service.equals(policy.serviceId())||!policy.effectiveAt(start))throw new IllegalArgumentException("SLA policy is not valid for tenant, service and start time");
  this.policyId=policy.id();this.policyVersion=policy.policyVersion();this.priority=Objects.requireNonNull(priority);this.startedAt=Objects.requireNonNull(start);
  SlaPolicy.Target target=policy.targetFor(priority);responseDueAt=calendar.addBusinessMinutes(start,target.responseBusinessMinutes()).toInstant();
  resolutionDueAt=calendar.addBusinessMinutes(start,target.resolutionBusinessMinutes()).toInstant();
 }
 public static SlaClock start(UUID id,UUID tenant,UUID service,UUID incident,SlaPolicy policy,String priority,Instant at,BusinessCalendar calendar){return new SlaClock(id,tenant,service,incident,policy,priority,at,calendar);}
 public void recordResponse(Instant at){if(respondedAt!=null)throw new IllegalStateException("Response already recorded");if(at.isBefore(startedAt))throw new IllegalArgumentException("Response precedes SLA start");respondedAt=Objects.requireNonNull(at);version++;}
 public void recordResolution(Instant at){if(resolvedAt!=null)throw new IllegalStateException("Resolution already recorded");if(at.isBefore(startedAt))throw new IllegalArgumentException("Resolution precedes SLA start");resolvedAt=Objects.requireNonNull(at);version++;}
 public boolean responseBreachedAt(Instant at){return respondedAt==null&&at.isAfter(responseDueAt);}
 public boolean resolutionBreachedAt(Instant at){return resolvedAt==null&&at.isAfter(resolutionDueAt);}
 public boolean responseMet(){return respondedAt!=null&&!respondedAt.isAfter(responseDueAt);}
 public boolean resolutionMet(){return resolvedAt!=null&&!resolvedAt.isAfter(resolutionDueAt);}
 public UUID id(){return id;}public UUID tenantId(){return tenantId;}public UUID serviceId(){return serviceId;}public UUID incidentId(){return incidentId;}
 public UUID policyId(){return policyId;}public long policyVersion(){return policyVersion;}public String priority(){return priority;}
 public Instant startedAt(){return startedAt;}public Instant responseDueAt(){return responseDueAt;}public Instant resolutionDueAt(){return resolutionDueAt;}
 public Instant respondedAt(){return respondedAt;}public Instant resolvedAt(){return resolvedAt;}public long version(){return version;}
}