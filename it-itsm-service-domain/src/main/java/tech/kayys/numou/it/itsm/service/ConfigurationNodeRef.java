package tech.kayys.numou.it.itsm.service;

import java.util.Objects;
import java.util.UUID;

/** Typed, tenant-scoped reference. Non-service identifiers remain owned by their source capability. */
public record ConfigurationNodeRef(ConfigurationNodeType type, UUID id, String externalReference, long sourceVersion) {
    public ConfigurationNodeRef {
        Objects.requireNonNull(type); Objects.requireNonNull(id);
        if(sourceVersion<0) throw new IllegalArgumentException("sourceVersion must not be negative");
        if(type==ConfigurationNodeType.EXTERNAL_CONFIGURATION_ITEM && (externalReference==null||externalReference.isBlank()))
            throw new IllegalArgumentException("externalReference is required for external configuration items");
    }
    public static ConfigurationNodeRef service(UUID id,long version){return new ConfigurationNodeRef(ConfigurationNodeType.IT_SERVICE,id,null,version);}
    public static ConfigurationNodeRef asset(UUID assetId,long assetVersion){return new ConfigurationNodeRef(ConfigurationNodeType.ASSET_REFERENCE,assetId,null,assetVersion);}
}