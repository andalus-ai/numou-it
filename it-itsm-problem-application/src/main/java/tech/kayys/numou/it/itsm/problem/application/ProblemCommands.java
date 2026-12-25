package tech.kayys.numou.it.itsm.problem.application;

import java.util.UUID;

public final class ProblemCommands {
    private ProblemCommands() {}
    public record Open(String rationale, String idempotencyKey) {
        public Open { required(rationale, "rationale"); required(idempotencyKey, "idempotencyKey"); }
    }
    public record Mutate(UUID problemId, long expectedVersion, String value, String idempotencyKey) {
        public Mutate { if (problemId == null || expectedVersion < 0) throw new IllegalArgumentException("problemId and expectedVersion are required"); required(idempotencyKey, "idempotencyKey"); }
    }
    public record LinkIncident(UUID problemId, UUID incidentId, long expectedVersion, String idempotencyKey) {
        public LinkIncident { if (problemId == null || incidentId == null || expectedVersion < 0) throw new IllegalArgumentException("ids and expectedVersion are required"); required(idempotencyKey, "idempotencyKey"); }
    }
    public record Transition(UUID problemId, long expectedVersion, String idempotencyKey) {
        public Transition { if (problemId == null || expectedVersion < 0) throw new IllegalArgumentException("problemId and expectedVersion are required"); required(idempotencyKey, "idempotencyKey"); }
    }
    private static void required(String value, String name) { if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required"); }
}