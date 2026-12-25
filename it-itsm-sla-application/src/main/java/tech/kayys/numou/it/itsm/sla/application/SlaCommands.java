package tech.kayys.numou.it.itsm.sla.application;
import java.util.UUID;
public final class SlaCommands {
 private SlaCommands(){}
 public record Start(UUID serviceId,UUID incidentId,String priority,String idempotencyKey){}
 public record Record(UUID clockId,long expectedVersion,String idempotencyKey){}
 public record Evaluate(UUID clockId,String idempotencyKey){}
}