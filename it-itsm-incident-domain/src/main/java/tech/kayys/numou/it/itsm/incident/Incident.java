package tech.kayys.numou.it.itsm.incident;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * ITSM incident aggregate. Persistence, authorization, tenant context
 * resolution and event publication belong to application/adapters.
 */
public final class Incident {
    private final IncidentId id;
    private final UUID tenantId;
    private final UUID reporterId;
    private final String title;
    private final String description;
    private final String category;
    private final Instant createdAt;

    private IncidentImpact impact;
    private IncidentUrgency urgency;
    private IncidentPriority priority;
    private IncidentStatus status;
    private UUID assigneeId;
    private Instant acknowledgedAt;
    private Instant restoredAt;
    private Instant resolvedAt;
    private Instant closedAt;
    private long version;

    private Incident(IncidentId id, UUID tenantId, UUID reporterId,
                     String title, String description, String category,
                     IncidentImpact impact, IncidentUrgency urgency,
                     IncidentPriorityPolicy priorityPolicy, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.tenantId = Objects.requireNonNull(tenantId, "tenantId");
        this.reporterId = Objects.requireNonNull(reporterId, "reporterId");
        this.title = requireText(title, "title", 200);
        this.description = requireText(description, "description", 10_000);
        this.category = requireText(category, "category", 80);
        this.impact = Objects.requireNonNull(impact, "impact");
        this.urgency = Objects.requireNonNull(urgency, "urgency");
        this.priority = Objects.requireNonNull(priorityPolicy, "priorityPolicy")
                .determine(impact, urgency);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.status = IncidentStatus.NEW;
        this.version = 0;
    }

    public static Incident register(IncidentId id, UUID tenantId, UUID reporterId,
                                    String title, String description, String category,
                                    IncidentImpact impact, IncidentUrgency urgency,
                                    IncidentPriorityPolicy priorityPolicy, Instant createdAt) {
        return new Incident(id, tenantId, reporterId, title, description, category,
                impact, urgency, priorityPolicy, createdAt);
    }

    public void acknowledge(UUID actorId, Instant at) {
        requireActor(actorId);
        requireStatus(IncidentStatus.NEW);
        acknowledgedAt = requireTime(at);
        status = IncidentStatus.ACKNOWLEDGED;
        changed(actorId);
    }

    public void assign(UUID actorId, UUID assigneeId) {
        requireActor(actorId);
        requireNotClosed();
        this.assigneeId = Objects.requireNonNull(assigneeId, "assigneeId");
        changed(actorId);
    }

    public void startInvestigation(UUID actorId) {
        requireActor(actorId);
        if (status != IncidentStatus.ACKNOWLEDGED) {
            throw invalidTransition("start investigation");
        }
        status = IncidentStatus.INVESTIGATING;
        changed(actorId);
    }

    public void restoreService(UUID actorId, Instant at) {
        requireActor(actorId);
        if (status != IncidentStatus.INVESTIGATING) {
            throw invalidTransition("restore service");
        }
        restoredAt = requireTime(at);
        status = IncidentStatus.RESTORED;
        changed(actorId);
    }

    public void resolve(UUID actorId, Instant at) {
        requireActor(actorId);
        if (status != IncidentStatus.RESTORED) {
            throw invalidTransition("resolve");
        }
        resolvedAt = requireTime(at);
        status = IncidentStatus.RESOLVED;
        changed(actorId);
    }

    public void close(UUID actorId, Instant at) {
        requireActor(actorId);
        if (status != IncidentStatus.RESOLVED) {
            throw invalidTransition("close");
        }
        closedAt = requireTime(at);
        status = IncidentStatus.CLOSED;
        changed(actorId);
    }

    public void reassess(UUID actorId, IncidentImpact impact, IncidentUrgency urgency,
                         IncidentPriorityPolicy policy) {
        requireActor(actorId);
        requireNotClosed();
        IncidentImpact nextImpact = Objects.requireNonNull(impact, "impact");
        IncidentUrgency nextUrgency = Objects.requireNonNull(urgency, "urgency");
        IncidentPriority nextPriority = Objects.requireNonNull(policy, "policy")
                .determine(nextImpact, nextUrgency);
        this.impact = nextImpact;
        this.urgency = nextUrgency;
        this.priority = nextPriority;
        changed(actorId);
    }

    private void requireStatus(IncidentStatus expected) {
        if (status != expected) {
            throw invalidTransition("expected " + expected);
        }
    }

    private void requireNotClosed() {
        if (status == IncidentStatus.CLOSED) {
            throw new IncidentDomainException("Closed incident cannot be changed");
        }
    }

    private IncidentDomainException invalidTransition(String action) {
        return new IncidentDomainException("Cannot " + action + " incident in state " + status);
    }

    private static void requireActor(UUID actorId) {
        Objects.requireNonNull(actorId, "actorId");
    }

    private void changed(UUID actorId) {
        version++;
    }

    private static Instant requireTime(Instant value) {
        return Objects.requireNonNull(value, "at");
    }

    private static String requireText(String value, String name, int maxLength) {
        if (value == null || value.isBlank() || value.length() > maxLength) {
            throw new IllegalArgumentException(name + " must be non-blank and at most " + maxLength + " characters");
        }
        return value.trim();
    }


    /**
     * Reconstitutes a persisted aggregate without replaying lifecycle commands.
     * Intended for repository adapters; all persisted invariants are validated here.
     */
    public static Incident reconstitute(IncidentId id, UUID tenantId, UUID reporterId,
                                        String title, String description, String category,
                                        IncidentImpact impact, IncidentUrgency urgency,
                                        IncidentPriority priority, IncidentStatus status,
                                        UUID assigneeId, Instant createdAt,
                                        Instant acknowledgedAt, Instant restoredAt,
                                        Instant resolvedAt, Instant closedAt, long version) {
        IncidentPriority persistedPriority = Objects.requireNonNull(priority, "priority");
        Incident incident = new Incident(id, tenantId, reporterId, title, description, category,
                impact, urgency, (i, u) -> persistedPriority, createdAt);
        incident.priority = persistedPriority;
        incident.status = Objects.requireNonNull(status, "status");
        incident.assigneeId = assigneeId;
        incident.acknowledgedAt = acknowledgedAt;
        incident.restoredAt = restoredAt;
        incident.resolvedAt = resolvedAt;
        incident.closedAt = closedAt;
        if (version < 0) throw new IllegalArgumentException("version must be non-negative");
        incident.version = version;
        incident.validatePersistedState();
        return incident;
    }

    private void validatePersistedState() {
        if (status.ordinal() >= IncidentStatus.ACKNOWLEDGED.ordinal() && acknowledgedAt == null)
            throw new IllegalArgumentException("acknowledgedAt is required for persisted status " + status);
        if (status.ordinal() >= IncidentStatus.RESTORED.ordinal() && restoredAt == null)
            throw new IllegalArgumentException("restoredAt is required for persisted status " + status);
        if (status.ordinal() >= IncidentStatus.RESOLVED.ordinal() && resolvedAt == null)
            throw new IllegalArgumentException("resolvedAt is required for persisted status " + status);
        if (status == IncidentStatus.CLOSED && closedAt == null)
            throw new IllegalArgumentException("closedAt is required for CLOSED incidents");
        if (acknowledgedAt != null && acknowledgedAt.isBefore(createdAt)
                || restoredAt != null && acknowledgedAt != null && restoredAt.isBefore(acknowledgedAt)
                || resolvedAt != null && restoredAt != null && resolvedAt.isBefore(restoredAt)
                || closedAt != null && resolvedAt != null && closedAt.isBefore(resolvedAt))
            throw new IllegalArgumentException("persisted lifecycle timestamps are out of order");
    }

    public IncidentId id() { return id; }
    public UUID tenantId() { return tenantId; }
    public UUID reporterId() { return reporterId; }
    public String title() { return title; }
    public String description() { return description; }
    public String category() { return category; }
    public IncidentImpact impact() { return impact; }
    public IncidentUrgency urgency() { return urgency; }
    public IncidentPriority priority() { return priority; }
    public IncidentStatus status() { return status; }
    public UUID assigneeId() { return assigneeId; }
    public Instant createdAt() { return createdAt; }
    public Instant acknowledgedAt() { return acknowledgedAt; }
    public Instant restoredAt() { return restoredAt; }
    public Instant resolvedAt() { return resolvedAt; }
    public Instant closedAt() { return closedAt; }
    public long version() { return version; }
}
