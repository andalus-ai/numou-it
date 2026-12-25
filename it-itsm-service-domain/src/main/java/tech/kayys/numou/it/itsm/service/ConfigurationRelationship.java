package tech.kayys.numou.it.itsm.service;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Relationship metadata only; it does not copy or mutate either endpoint aggregate. */
public record ConfigurationRelationship(UUID id, UUID tenantId, ConfigurationNodeRef source,
        ConfigurationNodeRef target, ConfigurationRelationshipType type, Instant validFrom,
        Instant validUntil, long version) {
    public ConfigurationRelationship {
        Objects.requireNonNull(id); Objects.requireNonNull(tenantId); Objects.requireNonNull(source);
        Objects.requireNonNull(target); Objects.requireNonNull(type); Objects.requireNonNull(validFrom);
        if(source.equals(target)) throw new IllegalArgumentException("Self relationships are not allowed");
        if(validUntil!=null && !validUntil.isAfter(validFrom)) throw new IllegalArgumentException("validUntil must be after validFrom");
        if(version<0) throw new IllegalArgumentException("version must not be negative");
    }
    public boolean activeAt(Instant instant){return !instant.isBefore(validFrom)&&(validUntil==null||instant.isBefore(validUntil));}
}