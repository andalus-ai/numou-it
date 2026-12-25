package tech.kayys.numou.it.itsm.change;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Change governance aggregate; execution is performed by external delivery systems. */
public final class Change {
    private final UUID id;
    private final UUID tenantId;
    private final UUID proposerId;
    private final Instant createdAt;
    private ChangeStatus status = ChangeStatus.DRAFT;
    private ChangeRisk risk;
    private String impactAssessment;
    private String rationale;
    private UUID relatedProblemId;
    private Instant windowStart;
    private Instant windowEnd;
    private UUID approvedBy;
    private Instant approvedAt;
    private String implementationEvidenceRef;
    private String reviewOutcome;
    private Instant reviewedAt;
    private long version;

    private Change(UUID id, UUID tenantId, UUID proposerId, String rationale, Instant createdAt) {
        this.id = Objects.requireNonNull(id);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.proposerId = Objects.requireNonNull(proposerId);
        this.rationale = requireText(rationale, "rationale", 4000);
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static Change propose(UUID id, UUID tenantId, UUID proposerId, String rationale, Instant createdAt) {
        return new Change(id, tenantId, proposerId, rationale, createdAt);
    }

    public void linkProblem(UUID problemId) {
        requireBeforeApproval();
        relatedProblemId = Objects.requireNonNull(problemId);
        version++;
    }

    public void assess(ChangeRisk risk, String impactAssessment) {
        requireStatus(ChangeStatus.DRAFT);
        this.risk = Objects.requireNonNull(risk);
        this.impactAssessment = requireText(impactAssessment, "impactAssessment", 4000);
        status = ChangeStatus.ASSESSED;
        version++;
    }

    public void requestApproval() {
        requireStatus(ChangeStatus.ASSESSED);
        status = ChangeStatus.AWAITING_APPROVAL;
        version++;
    }

    public void approve(UUID approverId, Instant at) {
        requireStatus(ChangeStatus.AWAITING_APPROVAL);
        this.approvedBy = Objects.requireNonNull(approverId);
        this.approvedAt = Objects.requireNonNull(at);
        status = ChangeStatus.APPROVED;
        version++;
    }

    public void reject(UUID approverId, Instant at) {
        requireStatus(ChangeStatus.AWAITING_APPROVAL);
        Objects.requireNonNull(approverId);
        Objects.requireNonNull(at);
        status = ChangeStatus.REJECTED;
        version++;
    }

    public void schedule(Instant start, Instant end) {
        requireStatus(ChangeStatus.APPROVED);
        Instant s = Objects.requireNonNull(start);
        Instant e = Objects.requireNonNull(end);
        if (!e.isAfter(s)) throw new IllegalArgumentException("Change window end must be after start");
        windowStart = s;
        windowEnd = e;
        status = ChangeStatus.SCHEDULED;
        version++;
    }

    public void startImplementation(Instant now) {
        requireStatus(ChangeStatus.SCHEDULED);
        Instant at = Objects.requireNonNull(now);
        if (at.isBefore(windowStart) || !at.isBefore(windowEnd)) {
            throw new IllegalStateException("Implementation must start within the approved change window");
        }
        status = ChangeStatus.IMPLEMENTING;
        version++;
    }

    public void recordImplementation(String evidenceRef) {
        requireStatus(ChangeStatus.IMPLEMENTING);
        implementationEvidenceRef = requireText(evidenceRef, "evidenceRef", 1000);
        status = ChangeStatus.IMPLEMENTED;
        version++;
    }

    public void review(String outcome, Instant at) {
        requireStatus(ChangeStatus.IMPLEMENTED);
        reviewOutcome = requireText(outcome, "reviewOutcome", 4000);
        reviewedAt = Objects.requireNonNull(at);
        status = ChangeStatus.REVIEWED;
        version++;
    }

    public void cancel() {
        if (status == ChangeStatus.IMPLEMENTED || status == ChangeStatus.REVIEWED
                || status == ChangeStatus.REJECTED || status == ChangeStatus.CANCELLED) {
            throw new IllegalStateException("Change cannot be cancelled from " + status);
        }
        status = ChangeStatus.CANCELLED;
        version++;
    }

    private void requireBeforeApproval() {
        if (status != ChangeStatus.DRAFT && status != ChangeStatus.ASSESSED) {
            throw new IllegalStateException("Problem link cannot change after approval is requested");
        }
    }
    private void requireStatus(ChangeStatus expected) {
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
    public UUID proposerId() { return proposerId; }
    public Instant createdAt() { return createdAt; }
    public ChangeStatus status() { return status; }
    public ChangeRisk risk() { return risk; }
    public String impactAssessment() { return impactAssessment; }
    public UUID relatedProblemId() { return relatedProblemId; }
    public Instant windowStart() { return windowStart; }
    public Instant windowEnd() { return windowEnd; }
    public UUID approvedBy() { return approvedBy; }
    public Instant approvedAt() { return approvedAt; }
    public String implementationEvidenceRef() { return implementationEvidenceRef; }
    public String reviewOutcome() { return reviewOutcome; }
    public Instant reviewedAt() { return reviewedAt; }
    public long version() { return version; }
}
