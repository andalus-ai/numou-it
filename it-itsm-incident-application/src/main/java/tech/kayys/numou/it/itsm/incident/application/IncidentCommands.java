package tech.kayys.numou.it.itsm.incident.application;

import tech.kayys.numou.it.itsm.incident.IncidentImpact;
import tech.kayys.numou.it.itsm.incident.IncidentUrgency;

import java.util.Objects;
import java.util.UUID;

public final class IncidentCommands {
    private IncidentCommands() {}

    public record Register(String idempotencyKey, String requestFingerprint,
                           String title, String description, String category,
                           IncidentImpact impact, IncidentUrgency urgency) {
        public Register {
            requireKey(idempotencyKey);
            requireKey(requestFingerprint);
            Objects.requireNonNull(impact, "impact");
            Objects.requireNonNull(urgency, "urgency");
        }
    }

    public record Acknowledge(UUID incidentId, long expectedVersion,
                              String idempotencyKey, String requestFingerprint) {
        public Acknowledge {
            Objects.requireNonNull(incidentId, "incidentId");
            requireVersion(expectedVersion);
            requireKey(idempotencyKey);
            requireKey(requestFingerprint);
        }
    }

    public record Assign(UUID incidentId, UUID assigneeId, long expectedVersion,
                         String idempotencyKey, String requestFingerprint) {
        public Assign {
            Objects.requireNonNull(incidentId, "incidentId");
            Objects.requireNonNull(assigneeId, "assigneeId");
            requireVersion(expectedVersion);
            requireKey(idempotencyKey);
            requireKey(requestFingerprint);
        }
    }

    private static void requireVersion(long version) {
        if (version < 0) throw new IllegalArgumentException("expectedVersion must be non-negative");
    }

    private static void requireKey(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("value must not be blank");
    }
}
