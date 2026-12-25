package tech.kayys.numou.it.itsm.service;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Published service option; service-level commitments are added by the SLM context. */
public final class ServiceOffering {
    private final UUID id, tenantId, serviceId;
    private final String name, description;
    private final Instant createdAt;
    private OfferingStatus status=OfferingStatus.DRAFT;
    private long version;
    private ServiceOffering(UUID id,UUID tenantId,UUID serviceId,String name,String description,Instant createdAt) {
        this.id=Objects.requireNonNull(id); this.tenantId=Objects.requireNonNull(tenantId); this.serviceId=Objects.requireNonNull(serviceId);
        this.name=text(name,"name",160); this.description=text(description,"description",2000); this.createdAt=Objects.requireNonNull(createdAt);
    }
    public static ServiceOffering define(UUID id,UUID tenantId,UUID serviceId,String name,String description,Instant createdAt) {
        return new ServiceOffering(id,tenantId,serviceId,name,description,createdAt);
    }
    public void makeAvailable(boolean parentServiceActive) {
        if(status!=OfferingStatus.DRAFT) throw new IllegalStateException("Only draft offerings can be published");
        if(!parentServiceActive) throw new IllegalStateException("Parent service must be active");
        status=OfferingStatus.AVAILABLE; version++;
    }
    public void withdraw() { if(status!=OfferingStatus.AVAILABLE) throw new IllegalStateException("Only available offerings can be withdrawn"); status=OfferingStatus.WITHDRAWN; version++; }
    private static String text(String v,String n,int max){if(v==null||v.isBlank()||v.length()>max)throw new IllegalArgumentException(n+" is required and must be at most "+max+" characters");return v.trim();}
    public UUID id(){return id;} public UUID tenantId(){return tenantId;} public UUID serviceId(){return serviceId;}
    public String name(){return name;} public String description(){return description;} public Instant createdAt(){return createdAt;}
    public OfferingStatus status(){return status;} public long version(){return version;}
}