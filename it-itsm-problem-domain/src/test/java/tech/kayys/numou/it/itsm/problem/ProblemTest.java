package tech.kayys.numou.it.itsm.problem;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

class ProblemTest {
    @Test void knownErrorRequiresCauseAndWorkaround() {
        var p = Problem.open(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), Instant.now());
        p.startInvestigation();
        assertThatThrownBy(p::markKnownError).isInstanceOf(IllegalStateException.class);
        p.documentRootCause("Connection pool exhaustion");
        p.documentWorkaround("Restart affected worker");
        p.markKnownError();
        assertThat(p.status()).isEqualTo(ProblemStatus.KNOWN_ERROR);
    }

    @Test void incidentLinksAreReferencesAndDoNotChangeIncidentLifecycle() {
        var p = Problem.open(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), Instant.now());
        var incident = UUID.randomUUID();
        p.linkIncident(incident);
        assertThat(p.relatedIncidentIds()).containsExactly(incident);
        assertThat(p.version()).isEqualTo(1);
    }

    @Test void closedProblemIsImmutable() {
        var p = Problem.open(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), Instant.now());
        p.startInvestigation();
        p.resolve(Instant.now());
        p.close(Instant.now());
        assertThatThrownBy(() -> p.linkIncident(UUID.randomUUID())).isInstanceOf(IllegalStateException.class);
    }
}
