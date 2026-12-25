package tech.kayys.numou.it.itsm.incident;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IncidentTest {
    private static final Instant NOW = Instant.parse("2026-12-25T00:00:00Z");

    private Incident incident() {
        return Incident.register(IncidentId.newId(), UUID.randomUUID(), UUID.randomUUID(),
                "Production API unavailable", "Requests to production API fail.",
                "availability", IncidentImpact.HIGH, IncidentUrgency.HIGH,
                IncidentPriorityPolicy.standard(), NOW);
    }

    @Test
    void derivesPriorityAndStartsNew() {
        Incident incident = incident();
        assertThat(incident.priority()).isEqualTo(IncidentPriority.P1);
        assertThat(incident.status()).isEqualTo(IncidentStatus.NEW);
        assertThat(incident.version()).isZero();
    }

    @Test
    void followsTheHappyPathAndIncrementsVersion() {
        Incident incident = incident();
        UUID actor = UUID.randomUUID();
        incident.acknowledge(actor, NOW.plusSeconds(1));
        incident.startInvestigation(actor);
        incident.restoreService(actor, NOW.plusSeconds(2));
        incident.resolve(actor, NOW.plusSeconds(3));
        incident.close(actor, NOW.plusSeconds(4));

        assertThat(incident.status()).isEqualTo(IncidentStatus.CLOSED);
        assertThat(incident.closedAt()).isEqualTo(NOW.plusSeconds(4));
        assertThat(incident.version()).isEqualTo(5);
    }

    @Test
    void rejectsInvalidTransitions() {
        Incident incident = incident();
        assertThatThrownBy(() -> incident.resolve(UUID.randomUUID(), NOW))
                .isInstanceOf(IncidentDomainException.class);
    }

    @Test
    void closedIncidentCannotBeReassignedOrReassessed() {
        Incident incident = incident();
        UUID actor = UUID.randomUUID();
        incident.acknowledge(actor, NOW);
        incident.startInvestigation(actor);
        incident.restoreService(actor, NOW);
        incident.resolve(actor, NOW);
        incident.close(actor, NOW);

        assertThatThrownBy(() -> incident.assign(actor, UUID.randomUUID()))
                .isInstanceOf(IncidentDomainException.class);
        assertThatThrownBy(() -> incident.reassess(actor, IncidentImpact.LOW,
                IncidentUrgency.LOW, IncidentPriorityPolicy.standard()))
                .isInstanceOf(IncidentDomainException.class);
    }

    @Test
    void nullActorDoesNotPartiallyMutateIncident() {
        Incident incident = incident();
        assertThatThrownBy(() -> incident.acknowledge(null, NOW))
                .isInstanceOf(NullPointerException.class);
        assertThat(incident.status()).isEqualTo(IncidentStatus.NEW);
        assertThat(incident.acknowledgedAt()).isNull();
        assertThat(incident.version()).isZero();
    }

    @Test
    void reassessmentRecomputesPriority() {
        Incident incident = incident();
        incident.reassess(UUID.randomUUID(), IncidentImpact.LOW,
                IncidentUrgency.LOW, IncidentPriorityPolicy.standard());

        assertThat(incident.priority()).isEqualTo(IncidentPriority.P4);
    }
}
