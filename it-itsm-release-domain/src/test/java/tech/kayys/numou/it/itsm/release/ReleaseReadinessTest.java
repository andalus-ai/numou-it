package tech.kayys.numou.it.itsm.release;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class ReleaseReadinessTest {
 @Test void approvalRequiresReviewIndependentActorAndEvidence(){
  UUID tenant=UUID.randomUUID(),proposer=UUID.randomUUID(),reviewer=UUID.randomUUID();
  var r=ReleaseReadiness.propose(UUID.randomUUID(),tenant,UUID.randomUUID(),UUID.randomUUID(),proposer,"REL-1","1.2.0","Routine release",Instant.now());
  r.addEvidence(new ReleaseEvidence(UUID.randomUUID(),tenant,ReleaseEvidenceType.BUILD,"numou-developer","build/42","42","sha256:abc",Instant.now(),proposer));
  r.requestReview();
  assertThrows(IllegalArgumentException.class,()->r.approve(proposer,Instant.now(),"approved",Set.of(ReleaseEvidenceType.BUILD)));
  assertThrows(IllegalStateException.class,()->r.approve(reviewer,Instant.now(),"approved",Set.of(ReleaseEvidenceType.SECURITY)));
  r.approve(reviewer,Instant.now(),"approved",Set.of(ReleaseEvidenceType.BUILD));
  assertEquals(ReleaseStatus.APPROVED,r.status());
 }
}