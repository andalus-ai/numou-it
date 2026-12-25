package tech.kayys.numou.it.itsm.service.application;

import tech.kayys.numou.it.itsm.service.*;
import tech.kayys.numou.it.itsm.application.ExecutionContext;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public final class ServicePorts {
    private ServicePorts() {}
    public interface Services {
        Optional<ItService> find(UUID tenantId,UUID serviceId);
        void save(ItService service,long expectedVersion);
    }
    public interface Offerings {
        Optional<ServiceOffering> findOffering(UUID tenantId,UUID offeringId);
        void saveOffering(ServiceOffering offering,long expectedVersion);
    }
    public interface Relationships {
        void save(UUID tenantId,ConfigurationRelationship relationship);
        Collection<ConfigurationRelationship> activeSnapshot(UUID tenantId);
    }
    public interface Authorization {
        void requireCreate(ExecutionContext context);
        void require(ExecutionContext context,String permission,UUID resourceId);
    }
    /** Adapters verify the referenced Asset/CI exists in the same tenant and return its current version. */
    public interface ExternalConfigurationReferences {
        long requireVisibleAsset(UUID tenantId,UUID assetId);
        long requireVisibleExternalItem(UUID tenantId,String reference);
    }
}