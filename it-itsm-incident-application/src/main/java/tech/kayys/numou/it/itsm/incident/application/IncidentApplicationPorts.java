package tech.kayys.numou.it.itsm.incident.application;

import tech.kayys.numou.it.itsm.incident.Incident;
import tech.kayys.numou.it.itsm.incident.IncidentId;
import java.util.Optional;
import java.util.UUID;

/** Incident-specific outbound ports. Shared transaction, idempotency, audit and event contracts live in the ITSM application kernel. */
public final class IncidentApplicationPorts {
    private IncidentApplicationPorts() {}

    public interface Repository {
        Optional<Incident> find(UUID tenantId, IncidentId incidentId);
        void save(Incident incident, long expectedVersion);
    }

    public interface Authorization {
        void require(tech.kayys.numou.it.itsm.application.ExecutionContext context, String permission, Incident incident);
        void requireCreate(tech.kayys.numou.it.itsm.application.ExecutionContext context);
    }

    public interface AssigneePolicy {
        void requireAssignable(UUID tenantId, UUID assigneeId);
    }
}
