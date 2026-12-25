package tech.kayys.numou.it.itsm.change.application;

import java.time.Instant;
import java.util.UUID;
import tech.kayys.numou.it.itsm.change.ChangeRisk;

public final class ChangeCommands {
    private ChangeCommands() {}
    public record Propose(String rationale, String idempotencyKey) {}
    public record Assess(UUID id,long version,ChangeRisk risk,String impact,String key) {}
    public record LinkProblem(UUID id,long version,UUID problemId,String key) {}
    public record Transition(UUID id,long version,String key) {}
    public record Decide(UUID id,long version,String reason,String key) {}
    public record Schedule(UUID id,long version,Instant start,Instant end,String key) {}
    public record Evidence(UUID id,long version,String evidenceRef,String key) {}
    public record Review(UUID id,long version,String outcome,String key) {}
}