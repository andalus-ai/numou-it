package tech.kayys.numou.it.itsm.sla.application;
import tech.kayys.numou.it.itsm.sla.*;
import java.util.*;
public final class SlaPorts {
 private SlaPorts(){}
 public interface Repository { Optional<SlaClock> find(UUID tenantId,UUID id); void save(SlaClock clock,long expectedVersion); }
 public interface PolicyCatalog { SlaPolicy requireEffectivePolicy(UUID tenantId,UUID serviceId,String priority,java.time.Instant at); BusinessCalendar requireCalendar(UUID tenantId,UUID serviceId); }
 public interface IncidentReferences { void requireIncidentForService(UUID tenantId,UUID serviceId,UUID incidentId); }
 public interface Authorization { void require(tech.kayys.numou.it.itsm.application.ExecutionContext context,String permission,UUID resourceId); }
 /** Must deduplicate by tenant, SLA clock, breach type and policy version. */
 public interface BreachReporter { void report(UUID tenantId,UUID incidentId,UUID policyId,long policyVersion,String breachType,java.time.Instant detectedAt); }
}