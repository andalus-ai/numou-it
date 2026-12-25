package tech.kayys.numou.it.itsm.sla;
import java.time.Instant;
import java.util.*;
public record SlaPolicy(UUID id,UUID tenantId,UUID serviceId,String policyKey,long policyVersion,
 Instant effectiveFrom,Instant effectiveUntil,Map<String,Target> targets) {
 public SlaPolicy {
  Objects.requireNonNull(id);Objects.requireNonNull(tenantId);Objects.requireNonNull(serviceId);
  if(policyKey==null||policyKey.isBlank()||policyVersion<1)throw new IllegalArgumentException("Policy key and positive version are required");
  Objects.requireNonNull(effectiveFrom);targets=Map.copyOf(targets);
  if(effectiveUntil!=null&&!effectiveUntil.isAfter(effectiveFrom))throw new IllegalArgumentException("Invalid policy effective interval");
  if(targets.isEmpty())throw new IllegalArgumentException("At least one priority target is required");
 }
 public Target targetFor(String priority){Target t=targets.get(priority);if(t==null)throw new IllegalArgumentException("No SLA target for priority "+priority);return t;}
 public boolean effectiveAt(Instant at){return !at.isBefore(effectiveFrom)&&(effectiveUntil==null||at.isBefore(effectiveUntil));}
 public record Target(long responseBusinessMinutes,long resolutionBusinessMinutes){
  public Target{if(responseBusinessMinutes<0||resolutionBusinessMinutes<0)throw new IllegalArgumentException("SLA targets cannot be negative");}
 }
}