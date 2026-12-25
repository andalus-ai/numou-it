package tech.kayys.numou.it.itsm.change;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

class ChangeTest {
    @Test void changeRequiresAssessmentApprovalAndWindowBeforeImplementation() {
        var start = Instant.parse("2026-12-26T10:00:00Z");
        var change = Change.propose(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "Upgrade service runtime", start.minusSeconds(3600));
        assertThatThrownBy(() -> change.schedule(start, start.plusSeconds(3600)))
                .isInstanceOf(IllegalStateException.class);
        change.assess(ChangeRisk.HIGH, "Customer-facing service; rollback required");
        change.requestApproval();
        change.approve(UUID.randomUUID(), start.minusSeconds(1800));
        change.schedule(start, start.plusSeconds(3600));
        assertThatThrownBy(() -> change.startImplementation(start.minusSeconds(1)))
                .isInstanceOf(IllegalStateException.class);
        change.startImplementation(start);
        change.recordImplementation("developer://deployment/evidence/123");
        change.review("Successful; no customer impact observed", start.plusSeconds(7200));
        assertThat(change.status()).isEqualTo(ChangeStatus.REVIEWED);
    }

    @Test void invalidWindowIsRejected() {
        var now = Instant.now();
        var change = Change.propose(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "Patch", now);
        change.assess(ChangeRisk.LOW, "Routine patch");
        change.requestApproval();
        change.approve(UUID.randomUUID(), now);
        assertThatThrownBy(() -> change.schedule(now, now)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void cancellationIsNotAllowedAfterImplementation() {
        var now = Instant.now();
        var change = Change.propose(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "Patch", now);
        change.assess(ChangeRisk.LOW, "Routine patch");
        change.requestApproval();
        change.approve(UUID.randomUUID(), now);
        change.schedule(now, now.plusSeconds(60));
        change.startImplementation(now);
        change.recordImplementation("evidence:1");
        assertThatThrownBy(change::cancel).isInstanceOf(IllegalStateException.class);
    }
}
