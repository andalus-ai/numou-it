package tech.kayys.numou.it.itsm.problem.application;

import tech.kayys.numou.it.itsm.problem.Problem;
import java.util.Optional;
import java.util.UUID;
import tech.kayys.numou.it.itsm.application.ExecutionContext;

public final class ProblemPorts {
    private ProblemPorts() {}
    public interface Repository { Optional<Problem> find(UUID tenantId, UUID problemId); void save(Problem problem, long expectedVersion); }
    public interface Authorization { void requireCreate(ExecutionContext context); void require(ExecutionContext context, String permission, Problem problem); }
    /** Must verify every incident exists and is visible in the same tenant. */
    public interface IncidentReferences { void requireVisible(UUID tenantId, UUID incidentId); }
}