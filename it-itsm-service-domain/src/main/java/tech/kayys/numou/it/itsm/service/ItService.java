package tech.kayys.numou.it.itsm.service;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** IT service definition and governance metadata; never owns the underlying assets. */
public final class ItService {
    private final UUID id, tenantId, ownerId;
    private final String name, description;
    private final Instant createdAt;
    private ServiceStatus status = ServiceStatus.DRAFT;
    private ServiceCriticality criticality;
    private long version;

    private ItService(UUID id, UUID tenantId, UUID ownerId, String name, String description,
                      ServiceCriticality criticality, Instant createdAt) {
        this.id=Objects.requireNonNull(id); this.tenantId=Objects.requireNonNull(tenantId);
        this.ownerId=Objects.requireNonNull(ownerId); this.name=text(name,"name",160);
        this.description=text(description,"description",4000); this.criticality=Objects.requireNonNull(criticality);
        this.createdAt=Objects.requireNonNull(createdAt);
    }
    public static ItService define(UUID id, UUID tenantId, UUID ownerId, String name, String description,
                                   ServiceCriticality criticality, Instant createdAt) {
        return new ItService(id,tenantId,ownerId,name,description,criticality,createdAt);
    }
    public void activate() { require(ServiceStatus.DRAFT); status=ServiceStatus.ACTIVE; version++; }
    public void suspend() { require(ServiceStatus.ACTIVE); status=ServiceStatus.SUSPENDED; version++; }
    public void resume() { require(ServiceStatus.SUSPENDED); status=ServiceStatus.ACTIVE; version++; }
    public void retire() {
        if(status==ServiceStatus.RETIRED) throw new IllegalStateException("Service is already retired");
        status=ServiceStatus.RETIRED; version++;
    }
    public void changeCriticality(ServiceCriticality value) {
        if(status==ServiceStatus.RETIRED) throw new IllegalStateException("Retired service is immutable");
        criticality=Objects.requireNonNull(value); version++;
    }
    private void require(ServiceStatus expected) { if(status!=expected) throw new IllegalStateException("Expected "+expected+" but was "+status); }
    private static String text(String v,String n,int max) { if(v==null||v.isBlank()||v.length()>max) throw new IllegalArgumentException(n+" is required and must be at most "+max+" characters"); return v.trim(); }
    public UUID id(){return id;} public UUID tenantId(){return tenantId;} public UUID ownerId(){return ownerId;}
    public String name(){return name;} public String description(){return description;} public Instant createdAt(){return createdAt;}
    public ServiceStatus status(){return status;} public ServiceCriticality criticality(){return criticality;} public long version(){return version;}
}