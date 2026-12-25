package tech.kayys.numou.it.itsm.service;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;

class ServiceImpactAnalyzerTest {
    @Test void traversesDependentsAndDetectsCyclesWithBoundedDepth() {
        UUID tenant=UUID.randomUUID(), a=UUID.randomUUID(), b=UUID.randomUUID(), c=UUID.randomUUID();
        var now=Instant.parse("2026-01-01T00:00:00Z");
        var rels=List.of(
            relationship(tenant,a,b,now), relationship(tenant,b,c,now), relationship(tenant,c,a,now));
        var result=ServiceImpactAnalyzer.analyze(tenant,ConfigurationNodeRef.service(a,0),rels,2);
        assertThat(result.impactedNodes()).containsEntry(ConfigurationNodeRef.service(c,0),1).containsEntry(ConfigurationNodeRef.service(b,0),2);
        assertThat(result.cycleDetected()).isTrue();
        assertThat(result.depthLimited()).isFalse();
    }
    @Test void reportsDepthTruncationWhenUnvisitedDependentsRemain() {
        UUID tenant=UUID.randomUUID(), a=UUID.randomUUID(), b=UUID.randomUUID(), c=UUID.randomUUID();
        var now=Instant.now();
        var result=ServiceImpactAnalyzer.analyze(tenant,ConfigurationNodeRef.service(a,0),
            List.of(relationship(tenant,b,a,now),relationship(tenant,c,b,now)),1);
        assertThat(result.impactedNodes()).containsKey(ConfigurationNodeRef.service(b,0));
        assertThat(result.depthLimited()).isTrue();
    }
    @Test void nodeIdentityIgnoresSnapshotVersionButKeepsNodeType() {
        UUID tenant=UUID.randomUUID(), changed=UUID.randomUUID(), dependent=UUID.randomUUID();
        var rel= new ConfigurationRelationship(UUID.randomUUID(),tenant,ConfigurationNodeRef.service(dependent,4),
            ConfigurationNodeRef.service(changed,2),ConfigurationRelationshipType.DEPENDS_ON,Instant.now(),null,0);
        var result=ServiceImpactAnalyzer.analyze(tenant,ConfigurationNodeRef.service(changed,9),List.of(rel),2);
        assertThat(result.impactedNodes()).containsKey(ConfigurationNodeRef.service(dependent,4));
    }
    @Test void ignoresRelationshipsFromOtherTenants() {
        UUID tenant=UUID.randomUUID(), other=UUID.randomUUID(), a=UUID.randomUUID(), b=UUID.randomUUID();
        var result=ServiceImpactAnalyzer.analyze(tenant,ConfigurationNodeRef.service(b,0),List.of(relationship(other,a,b,Instant.now())),3);
        assertThat(result.impactedNodes()).isEmpty();
    }
    private static ConfigurationRelationship relationship(UUID tenant,UUID source,UUID target,Instant at) {
        return new ConfigurationRelationship(UUID.randomUUID(),tenant,ConfigurationNodeRef.service(source,0),
            ConfigurationNodeRef.service(target,0),ConfigurationRelationshipType.DEPENDS_ON,at,null,0);
    }
}