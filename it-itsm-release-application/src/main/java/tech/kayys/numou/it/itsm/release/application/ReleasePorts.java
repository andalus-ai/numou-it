package tech.kayys.numou.it.itsm.release.application;
import tech.kayys.numou.it.itsm.release.*;
import tech.kayys.numou.it.itsm.application.ExecutionContext;
import java.util.*;
public final class ReleasePorts {
 private ReleasePorts(){}
 public interface Repository { Optional<ReleaseReadiness> find(UUID tenantId,UUID id); void save(ReleaseReadiness release,long expectedVersion); }
 public interface Authorization { void require(ExecutionContext context,String permission,UUID resourceId); }
 public interface GovernanceReferences { void requireActiveService(UUID tenantId,UUID serviceId); void requireApprovedChange(UUID tenantId,UUID changeId); }
 public interface EvidencePolicy { Set<ReleaseEvidenceType> requiredEvidence(UUID tenantId,UUID serviceId); }
}