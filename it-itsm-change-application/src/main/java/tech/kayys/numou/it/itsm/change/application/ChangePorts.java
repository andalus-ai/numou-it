package tech.kayys.numou.it.itsm.change.application;

import tech.kayys.numou.it.itsm.change.Change;
import tech.kayys.numou.it.itsm.application.ExecutionContext;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public final class ChangePorts {
    private ChangePorts() {}
    public interface Repository { Optional<Change> find(UUID tenantId, UUID changeId); void save(Change change, long expectedVersion); }
    public interface Authorization { void requireCreate(ExecutionContext context); void require(ExecutionContext context, String permission, Change change); }
    public interface ProblemReferences { void requireVisible(UUID tenantId, UUID problemId); }
    /** Enforces tenant calendar, blackout periods, maintenance policy and collision rules. */
    public interface ChangeWindowPolicy { void requireAvailable(UUID tenantId, UUID changeId, Instant start, Instant end); }
    /** Enforces separation of duties and any risk-based approval quorum. */
    public interface ApprovalPolicy { void requireCanApprove(UUID tenantId, UUID proposerId, UUID approverId, Change change); }
}