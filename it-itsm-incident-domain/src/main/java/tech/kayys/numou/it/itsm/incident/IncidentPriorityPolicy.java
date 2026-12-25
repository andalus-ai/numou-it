package tech.kayys.numou.it.itsm.incident;

import java.util.Objects;

/**
 * Default impact/urgency matrix. Deployments may supply another policy at the
 * application boundary; the domain aggregate stores the resolved priority.
 */
@FunctionalInterface
public interface IncidentPriorityPolicy {
    IncidentPriority determine(IncidentImpact impact, IncidentUrgency urgency);

    static IncidentPriorityPolicy standard() {
        return (impact, urgency) -> {
            Objects.requireNonNull(impact, "impact");
            Objects.requireNonNull(urgency, "urgency");
            return switch (impact) {
                case HIGH -> urgency == IncidentUrgency.HIGH
                        ? IncidentPriority.P1 : IncidentPriority.P2;
                case MEDIUM -> urgency == IncidentUrgency.HIGH
                        ? IncidentPriority.P2
                        : urgency == IncidentUrgency.MEDIUM
                            ? IncidentPriority.P3 : IncidentPriority.P4;
                case LOW -> urgency == IncidentUrgency.HIGH
                        ? IncidentPriority.P3 : IncidentPriority.P4;
            };
        };
    }
}
