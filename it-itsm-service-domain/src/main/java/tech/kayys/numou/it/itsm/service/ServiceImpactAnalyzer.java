package tech.kayys.numou.it.itsm.service;

import java.util.*;

/** Bounded, tenant-filtered impact traversal over a supplied relationship snapshot. */
public final class ServiceImpactAnalyzer {
    private ServiceImpactAnalyzer() {}
    public static ImpactResult analyze(UUID tenantId, UUID changedNodeId,
            Collection<ConfigurationRelationship> relationships, int maxDepth) {
        Objects.requireNonNull(tenantId); Objects.requireNonNull(changedNodeId); Objects.requireNonNull(relationships);
        if(maxDepth<1||maxDepth>32) throw new IllegalArgumentException("maxDepth must be between 1 and 32");
        Map<UUID,List<UUID>> dependents=new HashMap<>();
        for(ConfigurationRelationship r:relationships) {
            if(!tenantId.equals(r.tenantId())) continue;
            if(r.type()==ConfigurationRelationshipType.DEPENDS_ON || r.type()==ConfigurationRelationshipType.HOSTED_ON
                    || r.type()==ConfigurationRelationshipType.CONNECTS_TO) {
                dependents.computeIfAbsent(r.target().id(),ignored->new ArrayList<>()).add(r.source().id());
            }
        }
        LinkedHashMap<UUID,Integer> impacted=new LinkedHashMap<>();
        ArrayDeque<NodeDepth> queue=new ArrayDeque<>(); queue.add(new NodeDepth(changedNodeId,0));
        Set<UUID> visited=new HashSet<>(); visited.add(changedNodeId);
        boolean cycleDetected=false, depthLimited=false;
        while(!queue.isEmpty()) {
            NodeDepth current=queue.removeFirst();
            if(current.depth()>=maxDepth) {
                if(!dependents.getOrDefault(current.id(),List.of()).isEmpty()) depthLimited=true;
                continue;
            }
            for(UUID dependent:dependents.getOrDefault(current.id(),List.of())) {
                if(!visited.add(dependent)){cycleDetected=true;continue;}
                int depth=current.depth()+1; impacted.put(dependent,depth); queue.addLast(new NodeDepth(dependent,depth));
            }
        }
        return new ImpactResult(changedNodeId,Map.copyOf(impacted),cycleDetected,depthLimited);
    }
    private record NodeDepth(UUID id,int depth){}
    public record ImpactResult(UUID changedNodeId,Map<UUID,Integer> impactedServiceDepths,boolean cycleDetected,boolean depthLimited) {
        public ImpactResult { impactedServiceDepths=Map.copyOf(impactedServiceDepths); }
    }
}