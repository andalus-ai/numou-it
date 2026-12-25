package tech.kayys.numou.it.itsm.incident;

import java.util.Objects;
import java.util.UUID;

public record IncidentId(UUID value) {
    public IncidentId {
        Objects.requireNonNull(value, "value");
    }

    public static IncidentId newId() {
        return new IncidentId(UUID.randomUUID());
    }

    public static IncidentId of(UUID value) {
        return new IncidentId(value);
    }
}
