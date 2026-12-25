package tech.kayys.numou.it.itsm.application;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/** Shared infrastructure-neutral ports. Implementations must participate in one transaction where indicated. */
public final class ApplicationPorts {
    private ApplicationPorts() {}
    public interface UnitOfWork { <T> T execute(Supplier<T> work); }
    public interface Idempotency {
        <T> T execute(UUID tenantId, String operation, String key, String fingerprint, Class<T> resultType, Supplier<T> work);
    }
    public interface Audit { void record(AuditRecord record); }
    public interface Events { void append(List<DomainEvent> events); }
    public record AuditRecord(UUID tenantId, UUID actorId, String action, String aggregateId, long version, String correlationId) {}
    public record DomainEvent(UUID tenantId, String eventType, String aggregateId, long version, String correlationId) {}
}