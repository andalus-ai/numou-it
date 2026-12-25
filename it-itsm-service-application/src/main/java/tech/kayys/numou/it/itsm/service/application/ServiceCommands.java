package tech.kayys.numou.it.itsm.service.application;

import tech.kayys.numou.it.itsm.service.*;
import java.util.UUID;

public final class ServiceCommands {
    private ServiceCommands() {}
    public record Define(UUID ownerId,String name,String description,ServiceCriticality criticality,String idempotencyKey) {}
    public record ServiceTransition(UUID serviceId,long expectedVersion,String idempotencyKey) {}
    public record DefineOffering(UUID serviceId,String name,String description,String idempotencyKey) {}
    public record OfferingTransition(UUID offeringId,long expectedVersion,String idempotencyKey) {}
    public record AddRelationship(UUID sourceId,ConfigurationNodeType targetType,UUID targetId,String externalReference,
            ConfigurationRelationshipType relationshipType,long sourceVersion,String idempotencyKey) {}
}