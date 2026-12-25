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
    void reconstitutesPersistedLifecycleWithoutReplayingCommands() {
        UUID id = UUID.randomUUID();
        UUID tenant = UUID.randomUUID();
        UUID reporter = UUID.randomUUID();
        UUID assignee = UUID.randomUUID();
        Instant acknowledged = NOW.plusSeconds(1);
        Instant restored = NOW.plusSeconds(2);
        Instant resolved = NOW.plusSeconds(3);

        Incident restoredIncident = Incident.reconstitute(
                IncidentId.of(id), tenant, reporter, "API outage", "Production API unavailable",
                "availability", IncidentImpact.HIGH, IncidentUrgency.HIGH,
                IncidentPriority.P1, IncidentStatus.RESOLVED, assignee, NOW,
                acknowledged, restored, resolved, null, 4);

        assertThat(restoredIncident.id()).isEqualTo(IncidentId.of(id));
        assertThat(restoredIncident.tenantId()).isEqualTo(tenant);
        assertThat(restoredIncident.reporterId()).isEqualTo(reporter);
        assertThat(restoredIncident.assigneeId()).isEqualTo(assignee);
        assertThat(restoredIncident.status()).isEqualTo(IncidentStatus.RESOLVED);
        assertThat(restoredIncident.version()).isEqualTo(4);
        assertThat(restoredIncident.resolvedAt()).isEqualTo(resolved);
    }

    @Test
    void rejectsInconsistentPersistedLifecycleTimestamps() {
        assertThatThrownBy(() -> Incident.reconstitute(
                IncidentId.newId(), UUID.randomUUID(), UUID.randomUUID(),
                "API outage", "Production API unavailable", "availability",
                IncidentImpact.HIGH, IncidentUrgency.HIGH, IncidentPriority.P1,
                IncidentStatus.CLOSED, null, NOW, null, null, null, null, 3))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void reassessmentRecomputesPriority() {
        Incident incident = incident();
        incident.reassess(UUID.randomUUID(), IncidentImpact.LOW,
                IncidentUrgency.LOW, IncidentPriorityPolicy.standard());

        assertThat(incident.priority()).isEqualTo(IncidentPriority.P4);
    }
}
