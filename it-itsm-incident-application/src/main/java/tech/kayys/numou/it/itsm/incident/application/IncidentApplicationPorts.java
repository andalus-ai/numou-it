package tech.kayys.numou.it.itsm.incident.application;

import tech.kayys.numou.it.itsm.incident.Incident;
import tech.kayys.numou.it.itsm.incident.IncidentId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/** Outbound ports required by incident use cases; adapters own their implementations. */
public final class IncidentApplicationPorts {
    private IncidentApplicationPorts() {}

    public interface Repository {
        Optional<Incident> find(UUID tenantId, IncidentId incidentId);
        void save(Incident incident, long expectedVersion);
    }

    public interface Authorization {
        void require(ExecutionContext context, String permission, Incident incident);
        void requireCreate(ExecutionContext context);
    }

    public interface AssigneePolicy {
        void requireAssignable(UUID tenantId, UUID assigneeId);
    }

    public interface UnitOfWork {
        <T> T execute(Supplier<T> work);
    }

    public interface Idempotency {
        <T> T execute(UUID tenantId, String operation, String key,
                      String requestFingerprint, Class<T> resultType, Supplier<T> work);
    }

    public interface Audit {
        void record(AuditRecord record);
    }

    public interface Events {
        void append(List<IncidentEvent> events);
    }

    public record AuditRecord(UUID tenantId, UUID actorId, String action,
                              String aggregateId, long aggregateVersion,
                              String correlationId) {}

    public record IncidentEvent(UUID tenantId, String eventType, String aggregateId,
                                long aggregateVersion, String correlationId) {}
}
