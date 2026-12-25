package tech.kayys.numou.it.itsm.release;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
/** Immutable reference to evidence owned by its source system. */
public record ReleaseEvidence(UUID id, UUID tenantId, ReleaseEvidenceType type, String sourceSystem,
 String externalReference, String version, String digest, Instant observedAt, UUID recordedBy) {
 public ReleaseEvidence {
  Objects.requireNonNull(id); Objects.requireNonNull(tenantId); Objects.requireNonNull(type);
  required(sourceSystem,"sourceSystem"); required(externalReference,"externalReference");
  required(version,"version"); Objects.requireNonNull(observedAt); Objects.requireNonNull(recordedBy);
 }
 private static void required(String v,String n){if(v==null||v.isBlank())throw new IllegalArgumentException(n+" is required");}
}