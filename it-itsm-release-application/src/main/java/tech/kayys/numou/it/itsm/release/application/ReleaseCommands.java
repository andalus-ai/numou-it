package tech.kayys.numou.it.itsm.release.application;
import tech.kayys.numou.it.itsm.release.ReleaseEvidenceType;
import java.util.UUID;
public final class ReleaseCommands {
 private ReleaseCommands(){}
 public record Propose(UUID serviceId,UUID changeId,String releaseKey,String version,String rationale,String idempotencyKey){}
 public record Change(UUID releaseId,long expectedVersion,String reason,String idempotencyKey){}
 public record Evidence(UUID releaseId,long expectedVersion,ReleaseEvidenceType type,String sourceSystem,String reference,String evidenceVersion,String digest,String idempotencyKey){}
}