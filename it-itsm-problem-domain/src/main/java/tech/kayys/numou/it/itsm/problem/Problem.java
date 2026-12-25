package tech.kayys.numou.it.itsm.problem;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Problem lifecycle is independent from the lifecycle of every linked incident. */
public final class Problem {
    private final UUID id;
    private final UUID tenantId;
    private final UUID reporterId;
    private final Instant createdAt;
    private final String problemStatement;
    private final Set<UUID> relatedIncidentIds = new LinkedHashSet<>();
    private ProblemStatus status = ProblemStatus.OPEN;
    private String rootCause;
    private String workaround;
    private Instant resolvedAt;
    private Instant closedAt;
    private long version;

    private Problem(UUID id, UUID tenantId, UUID reporterId, String problemStatement, Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.reporterId = Objects.requireNonNull(reporterId);
        this.problemStatement = requireText(problemStatement, "problemStatement", 4000);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static Problem open(UUID id, UUID tenantId, UUID reporterId, Instant createdAt) {
        return new Problem(id, tenantId, reporterId, "Unspecified problem", createdAt);
    }

    public static Problem open(UUID id, UUID tenantId, UUID reporterId, String problemStatement, Instant createdAt) {
        return new Problem(id, tenantId, reporterId, problemStatement, createdAt);
    }

    public void linkIncident(UUID incidentId) {
        requireMutable();
        if (relatedIncidentIds.add(Objects.requireNonNull(incidentId))) version++;
    }

    public void unlinkIncident(UUID incidentId) {
        requireMutable();
        if (relatedIncidentIds.remove(Objects.requireNonNull(incidentId))) version++;
    }

    public void startInvestigation() {
        requireStatus(ProblemStatus.OPEN);
        status = ProblemStatus.INVESTIGATING;
        version++;
    }

    public void documentRootCause(String value) {
        requireMutable();
        rootCause = requireText(value, "rootCause", 4000);
        version++;
    }

    public void documentWorkaround(String value) {
        requireMutable();
        workaround = requireText(value, "workaround", 4000);
        version++;
    }

    public void markKnownError() {
        requireStatus(ProblemStatus.INVESTIGATING);
        if (rootCause == null || workaround == null) {
            throw new IllegalStateException("Known error requires a documented root cause and workaround");
        }
        status = ProblemStatus.KNOWN_ERROR;
        version++;
    }

    public void resolve(Instant at) {
        if (status != ProblemStatus.INVESTIGATING && status != ProblemStatus.KNOWN_ERROR) {
            throw new IllegalStateException("Problem must be investigated before resolution");
        }
        resolvedAt = Objects.requireNonNull(at);
        status = ProblemStatus.RESOLVED;
        version++;
    }

    public void close(Instant at) {
        requireStatus(ProblemStatus.RESOLVED);
        closedAt = Objects.requireNonNull(at);
        status = ProblemStatus.CLOSED;
        version++;
    }

    private void requireMutable() {
        if (status == ProblemStatus.RESOLVED || status == ProblemStatus.CLOSED) {
            throw new IllegalStateException("Resolved or closed problem cannot be changed");
        }
    }

    private void requireStatus(ProblemStatus expected) {
        if (status != expected) throw new IllegalStateException("Expected " + expected + " but was " + status);
    }

    private static String requireText(String value, String name, int max) {
        if (value == null || value.isBlank() || value.length() > max) {
            throw new IllegalArgumentException(name + " must be non-blank and at most " + max + " characters");
        }
        return value.trim();
    }

    public UUID id() { return id; }
    public UUID tenantId() { return tenantId; }
    public UUID reporterId() { return reporterId; }
    public Instant createdAt() { return createdAt; }
    public String problemStatement() { return problemStatement; }
    public Set<UUID> relatedIncidentIds() { return Set.copyOf(relatedIncidentIds); }
    public ProblemStatus status() { return status; }
    public String rootCause() { return rootCause; }
    public String workaround() { return workaround; }
    public Instant resolvedAt() { return resolvedAt; }
    public Instant closedAt() { return closedAt; }
    public long version() { return version; }
}
