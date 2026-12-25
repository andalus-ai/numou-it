package tech.kayys.numou.it.itsm.release;
import java.time.Instant;
import java.util.*;
public final class ReleaseReadiness {
 private final UUID id,tenantId,serviceId,changeId,proposerId;
 private final String releaseKey,releaseVersion,rationale;
 private final Instant createdAt;
 private final List<ReleaseEvidence> evidence=new ArrayList<>();
 private ReleaseStatus status=ReleaseStatus.DRAFT;
 private UUID decidedBy; private Instant decidedAt; private String decisionReason; private long version;
 private ReleaseReadiness(UUID id,UUID tenantId,UUID serviceId,UUID changeId,UUID proposerId,String key,String releaseVersion,String rationale,Instant now){
  this.id=Objects.requireNonNull(id);this.tenantId=Objects.requireNonNull(tenantId);this.serviceId=Objects.requireNonNull(serviceId);
  this.changeId=Objects.requireNonNull(changeId);this.proposerId=Objects.requireNonNull(proposerId);
  this.releaseKey=required(key,"releaseKey");this.releaseVersion=required(releaseVersion,"version");this.rationale=required(rationale,"rationale");this.createdAt=Objects.requireNonNull(now);
 }
 public static ReleaseReadiness propose(UUID id,UUID tenant,UUID service,UUID change,UUID proposer,String key,String releaseVersion,String rationale,Instant now){
  return new ReleaseReadiness(id,tenant,service,change,proposer,key,releaseVersion,rationale,now);
 }
 public void addEvidence(ReleaseEvidence item){
  mutable();Objects.requireNonNull(item);if(!tenantId.equals(item.tenantId()))throw new IllegalArgumentException("Evidence tenant mismatch");
  if(evidence.stream().anyMatch(e->e.type()==item.type()&&e.sourceSystem().equals(item.sourceSystem())&&e.externalReference().equals(item.externalReference())&&e.version().equals(item.version())))
   throw new IllegalStateException("Duplicate evidence reference");
  evidence.add(item);version++;
 }
 public void requestReview(){mutable();if(status!=ReleaseStatus.DRAFT&&status!=ReleaseStatus.REJECTED)throw new IllegalStateException("Release cannot enter review");status=ReleaseStatus.IN_REVIEW;version++;}
 public void approve(UUID actor,Instant at,String reason,Set<ReleaseEvidenceType> required){
  reviewing();independent(actor);requireEvidence(required);status=ReleaseStatus.APPROVED;decision(actor,at,reason);
 }
 public void reject(UUID actor,Instant at,String reason){reviewing();independent(actor);status=ReleaseStatus.REJECTED;decision(actor,at,reason);}
 public void acceptOperationally(UUID actor,Instant at,String reference){
  if(status!=ReleaseStatus.APPROVED)throw new IllegalStateException("Only approved releases can be accepted");
  required(reference,"acceptanceReference");decision(actor,at,reference);status=ReleaseStatus.OPERATIONALLY_ACCEPTED;
 }
 public void cancel(){mutable();if(status==ReleaseStatus.OPERATIONALLY_ACCEPTED)throw new IllegalStateException("Accepted release cannot be cancelled");status=ReleaseStatus.CANCELLED;version++;}
 private void reviewing(){if(status!=ReleaseStatus.IN_REVIEW)throw new IllegalStateException("Release is not under review");}
 private void independent(UUID actor){if(actor==null||actor.equals(proposerId))throw new IllegalArgumentException("Decision maker must differ from proposer");}
 private void requireEvidence(Set<ReleaseEvidenceType> required){if(required==null)return;Set<ReleaseEvidenceType> found=new HashSet<>();evidence.forEach(e->found.add(e.type()));if(!found.containsAll(required))throw new IllegalStateException("Required release evidence is missing");}
 private void decision(UUID actor,Instant at,String reason){decidedBy=Objects.requireNonNull(actor);decidedAt=Objects.requireNonNull(at);decisionReason=required(reason,"decisionReason");version++;}
 private void mutable(){if(status==ReleaseStatus.CANCELLED||status==ReleaseStatus.OPERATIONALLY_ACCEPTED)throw new IllegalStateException("Release is immutable");}
 private static String required(String v,String n){if(v==null||v.isBlank())throw new IllegalArgumentException(n+" is required");return v;}
 public UUID id(){return id;} public UUID tenantId(){return tenantId;} public UUID serviceId(){return serviceId;} public UUID changeId(){return changeId;}
 public UUID proposerId(){return proposerId;} public String releaseKey(){return releaseKey;} public String releaseVersion(){return releaseVersion;}
 public String rationale(){return rationale;} public Instant createdAt(){return createdAt;} public List<ReleaseEvidence> evidence(){return List.copyOf(evidence);}
 public ReleaseStatus status(){return status;} public UUID decidedBy(){return decidedBy;} public Instant decidedAt(){return decidedAt;}
 public String decisionReason(){return decisionReason;} public long version(){return version;}
}