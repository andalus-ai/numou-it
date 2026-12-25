package tech.kayys.numou.it.itsm.incident.application;

import org.junit.jupiter.api.Test;
import tech.kayys.numou.it.itsm.incident.IncidentImpact;
import tech.kayys.numou.it.itsm.incident.IncidentUrgency;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IncidentCommandsTest {
    @Test
    void registerRequiresIdempotencyAndFingerprint() {
        assertThatThrownBy(() -> new IncidentCommands.Register(" ", "fingerprint",
                "title", "description", "network", IncidentImpact.HIGH, IncidentUrgency.HIGH))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new IncidentCommands.Register("key", "",
                "title", "description", "network", IncidentImpact.HIGH, IncidentUrgency.HIGH))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void assignRequiresIncidentAndAssignee() {
        assertThatThrownBy(() -> new IncidentCommands.Assign(null, UUID.randomUUID(),
                0, "key", "fingerprint")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new IncidentCommands.Assign(UUID.randomUUID(), null,
                0, "key", "fingerprint")).isInstanceOf(NullPointerException.class);
    }

    @Test
    void executionContextDefensivelyCopiesAuthorities() {
        var authorities = new java.util.HashSet<String>();
        authorities.add("itsm.incident.read");
        var context = new ExecutionContext(UUID.randomUUID(), UUID.randomUUID(),
                authorities, "corr-1");
        authorities.clear();
        assertThat(context.authorities()).containsExactly("itsm.incident.read");
    }
}
