package tech.kayys.numou.it.itsm.application;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Trusted context supplied by the runtime authentication adapter, never request-body identity fields. */
public record ExecutionContext(UUID tenantId, UUID actorId, Set<String> authorities, String correlationId) {
    public ExecutionContext {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(actorId, "actorId");
        authorities = Set.copyOf(Objects.requireNonNull(authorities, "authorities"));
        if (correlationId == null || correlationId.isBlank()) throw new IllegalArgumentException("correlationId is required");
    }
    public boolean hasAuthority(String authority) { return authorities.contains(Objects.requireNonNull(authority)); }
}