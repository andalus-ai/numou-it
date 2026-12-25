package tech.kayys.numou.it.itsm.service.application;

import tech.kayys.numou.it.itsm.application.*;
import tech.kayys.numou.it.itsm.service.*;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import static tech.kayys.numou.it.itsm.application.ApplicationPorts.*;
import static tech.kayys.numou.it.itsm.service.application.ServicePorts.*;

public final class ServiceApplicationService {
    private final Services services; private final Offerings offerings; private final Relationships relationships;
    private final Authorization authorization; private final ExternalConfigurationReferences externalRefs;
    private final UnitOfWork unitOfWork; private final Idempotency idempotency; private final Audit audit; private final Events events; private final Clock clock;
    public ServiceApplicationService(Services services,Offerings offerings,Relationships relationships,Authorization authorization,
            ExternalConfigurationReferences externalRefs,UnitOfWork unitOfWork,Idempotency idempotency,Audit audit,Events events,Clock clock) {
        this.services=Objects.requireNonNull(services); this.offerings=Objects.requireNonNull(offerings);
        this.relationships=Objects.requireNonNull(relationships); this.authorization=Objects.requireNonNull(authorization);
        this.externalRefs=Objects.requireNonNull(externalRefs); this.unitOfWork=Objects.requireNonNull(unitOfWork);
        this.idempotency=Objects.requireNonNull(idempotency); this.audit=Objects.requireNonNull(audit);
        this.events=Objects.requireNonNull(events); this.clock=Objects.requireNonNull(clock);
    }
    public ItService define(ExecutionContext c,ServiceCommands.Define cmd) {
        Objects.requireNonNull(c); Objects.requireNonNull(cmd); required(cmd.idempotencyKey(),"idempotencyKey");
        authorization.requireCreate(c);
        return idempotency.execute(c.tenantId(),"itsm.service.define",cmd.idempotencyKey(),fingerprint(cmd),ItService.class,()->unitOfWork.execute(()->{
            ItService s=ItService.define(UUID.randomUUID(),c.tenantId(),cmd.ownerId(),cmd.name(),cmd.description(),cmd.criticality(),clock.instant());
            services.save(s,-1); record(c,s.id(),s.version(),"SERVICE_DEFINED"); return s;
        }));
    }
    public ItService activate(ExecutionContext c,ServiceCommands.ServiceTransition cmd) {
        return mutateService(c,cmd,"itsm.service.activate",ItService::activate,"SERVICE_ACTIVATED");
    }
    public ItService suspend(ExecutionContext c,ServiceCommands.ServiceTransition cmd) {
        return mutateService(c,cmd,"itsm.service.suspend",ItService::suspend,"SERVICE_SUSPENDED");
    }
    public ItService resume(ExecutionContext c,ServiceCommands.ServiceTransition cmd) {
        return mutateService(c,cmd,"itsm.service.resume",ItService::resume,"SERVICE_RESUMED");
    }
    public ItService retire(ExecutionContext c,ServiceCommands.ServiceTransition cmd) {
        return mutateService(c,cmd,"itsm.service.retire",ItService::retire,"SERVICE_RETIRED");
    }
    public ServiceOffering defineOffering(ExecutionContext c,ServiceCommands.DefineOffering cmd) {
        required(cmd.idempotencyKey(),"idempotencyKey");
        return idempotency.execute(c.tenantId(),"itsm.service.offering.define",cmd.idempotencyKey(),fingerprint(cmd),ServiceOffering.class,()->unitOfWork.execute(()->{
            ItService service=load(c,cmd.serviceId()); authorization.require(c,"itsm.service.offering.define",service.id());
            ServiceOffering offering=ServiceOffering.define(UUID.randomUUID(),c.tenantId(),service.id(),cmd.name(),cmd.description(),clock.instant());
            offerings.saveOffering(offering,-1); record(c,offering.id(),offering.version(),"SERVICE_OFFERING_DEFINED"); return offering;
        }));
    }
    public ServiceOffering publishOffering(ExecutionContext c,ServiceCommands.OfferingTransition cmd) {
        return mutateOffering(c,cmd,"itsm.service.offering.publish",o->{
            ItService service=load(c,o.serviceId()); o.makeAvailable(service.status()==ServiceStatus.ACTIVE);
        },"SERVICE_OFFERING_PUBLISHED");
    }
    public ServiceOffering withdrawOffering(ExecutionContext c,ServiceCommands.OfferingTransition cmd) {
        return mutateOffering(c,cmd,"itsm.service.offering.withdraw",ServiceOffering::withdraw,"SERVICE_OFFERING_WITHDRAWN");
    }
    public ConfigurationRelationship addRelationship(ExecutionContext c,ServiceCommands.AddRelationship cmd) {
        Objects.requireNonNull(c); required(cmd.idempotencyKey(),"idempotencyKey");
        return idempotency.execute(c.tenantId(),"itsm.service.relationship.add",cmd.idempotencyKey(),fingerprint(cmd),ConfigurationRelationship.class,()->unitOfWork.execute(()->{
            ItService source=load(c,cmd.sourceId()); authorization.require(c,"itsm.service.relationship.add",source.id());
            if(source.version()!=cmd.sourceVersion()) throw new IllegalStateException("Source service version conflict");
            ConfigurationNodeRef target=switch(cmd.targetType()) {
                case IT_SERVICE -> { ItService targetService=load(c,cmd.targetId()); yield ConfigurationNodeRef.service(targetService.id(),targetService.version()); }
                case ASSET_REFERENCE -> ConfigurationNodeRef.asset(cmd.targetId(),externalRefs.requireVisibleAsset(c.tenantId(),cmd.targetId()));
                case EXTERNAL_CONFIGURATION_ITEM -> new ConfigurationNodeRef(ConfigurationNodeType.EXTERNAL_CONFIGURATION_ITEM,
                    UUID.nameUUIDFromBytes(required(cmd.externalReference(),"externalReference").getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                    cmd.externalReference(),externalRefs.requireVisibleExternalItem(c.tenantId(),cmd.externalReference()));
            };
            ConfigurationRelationship relationship=new ConfigurationRelationship(UUID.randomUUID(),c.tenantId(),
                ConfigurationNodeRef.service(source.id(),cmd.sourceVersion()),target,cmd.relationshipType(),clock.instant(),null,0);
            relationships.save(c.tenantId(),relationship); record(c,relationship.id(),relationship.version(),"CONFIGURATION_RELATIONSHIP_ADDED"); return relationship;
        }));
    }
    public ServiceImpactAnalyzer.ImpactResult analyzeImpact(ExecutionContext c,ConfigurationNodeRef changedNode,int maxDepth) {
        Objects.requireNonNull(c); Objects.requireNonNull(changedNode);
        authorization.require(c,"itsm.service.impact.read",changedNode.id());
        return ServiceImpactAnalyzer.analyze(c.tenantId(),changedNode,relationships.activeSnapshot(c.tenantId()),maxDepth);
    }
    private ItService mutateService(ExecutionContext c,ServiceCommands.ServiceTransition cmd,String op,java.util.function.Consumer<ItService> action,String event) {
        return idempotency.execute(c.tenantId(),op,cmd.idempotencyKey(),fingerprint(cmd),ItService.class,()->unitOfWork.execute(()->{
            ItService s=load(c,cmd.serviceId()); authorization.require(c,op,s.id()); version(s.version(),cmd.expectedVersion());
            action.accept(s); services.save(s,cmd.expectedVersion()); record(c,s.id(),s.version(),event); return s;
        }));
    }
    private ServiceOffering mutateOffering(ExecutionContext c,ServiceCommands.OfferingTransition cmd,String op,java.util.function.Consumer<ServiceOffering> action,String event) {
        return idempotency.execute(c.tenantId(),op,cmd.idempotencyKey(),fingerprint(cmd),ServiceOffering.class,()->unitOfWork.execute(()->{
            ServiceOffering o=offerings.findOffering(c.tenantId(),cmd.offeringId()).orElseThrow(()->new IllegalArgumentException("Offering not found"));
            authorization.require(c,op,o.id()); version(o.version(),cmd.expectedVersion()); action.accept(o);
            offerings.saveOffering(o,cmd.expectedVersion()); record(c,o.id(),o.version(),event); return o;
        }));
    }
    private ItService load(ExecutionContext c,UUID id) {
        return services.find(c.tenantId(),id).orElseThrow(()->new IllegalArgumentException("Service not found"));
    }
    private static void version(long actual,long expected){if(actual!=expected)throw new IllegalStateException("Aggregate version conflict");}
    private void record(ExecutionContext c,UUID id,long version,String type) {
        audit.record(new AuditRecord(c.tenantId(),c.actorId(),type,id.toString(),version,c.correlationId()));
        events.append(List.of(new DomainEvent(c.tenantId(),type,id.toString(),version,c.correlationId())));
    }
    private static void required(String v,String n){if(v==null||v.isBlank())throw new IllegalArgumentException(n+" is required");}
    private static String fingerprint(Object command) {
        try{return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(command.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)));}
        catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
}