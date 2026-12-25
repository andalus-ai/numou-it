package tech.kayys.numou.it.itsm.incident.application;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Trusted context resolved by the authentication/runtime adapter.
 * Never construct this from tenant or actor identifiers supplied in a request body.
 */
public record ExecutionContext(UUID tenantId, UUID actorId, Set<String> authorities,
                               String correlationId) {
    public ExecutionContext {
        Objects.requireNonNull(tenantId, "tenantId");
        Objects.requireNonNull(actorId, "actorId");
        authorities = Set.copyOf(Objects.requireNonNull(authorities, "authorities"));
        if (correlationId == null || correlationId.isBlank()) {
            throw new IllegalArgumentException("correlationId must not be blank");
        }
    }

    public boolean hasAuthority(String authority) {
        return authorities.contains(Objects.requireNonNull(authority, "authority"));
    }
}
