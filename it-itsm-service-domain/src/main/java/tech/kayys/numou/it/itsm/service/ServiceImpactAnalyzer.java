package tech.kayys.numou.it.itsm.service;

import java.util.*;

/** Bounded, tenant-filtered impact traversal over a supplied relationship snapshot. */
public final class ServiceImpactAnalyzer {
    private ServiceImpactAnalyzer() {}
    public static ImpactResult analyze(UUID tenantId, ConfigurationNodeRef changedNode,
            Collection<ConfigurationRelationship> relationships, int maxDepth) {
        Objects.requireNonNull(tenantId); Objects.requireNonNull(changedNode); Objects.requireNonNull(relationships);
        if(maxDepth<1||maxDepth>32) throw new IllegalArgumentException("maxDepth must be between 1 and 32");
        Map<NodeIdentity,List<ConfigurationNodeRef>> dependents=new HashMap<>();
        for(ConfigurationRelationship r:relationships) {
            if(!tenantId.equals(r.tenantId())) continue;
            if(r.type()==ConfigurationRelationshipType.DEPENDS_ON || r.type()==ConfigurationRelationshipType.HOSTED_ON
                    || r.type()==ConfigurationRelationshipType.CONNECTS_TO) {
                dependents.computeIfAbsent(NodeIdentity.of(r.target()),ignored->new ArrayList<>()).add(r.source());
            }
        }
        LinkedHashMap<ConfigurationNodeRef,Integer> impacted=new LinkedHashMap<>();
        ArrayDeque<NodeDepth> queue=new ArrayDeque<>(); queue.add(new NodeDepth(changedNode,0));
        Set<NodeIdentity> visited=new HashSet<>(); visited.add(NodeIdentity.of(changedNode));
        boolean cycleDetected=false, depthLimited=false;
        while(!queue.isEmpty()) {
            NodeDepth current=queue.removeFirst();
            List<ConfigurationNodeRef> next=dependents.getOrDefault(NodeIdentity.of(current.node()),List.of());
            if(current.depth()>=maxDepth) {
                if(next.stream().anyMatch(node -> !visited.contains(NodeIdentity.of(node)))) depthLimited=true;
                continue;
            }
            for(ConfigurationNodeRef dependent:next) {
                if(!visited.add(NodeIdentity.of(dependent))){cycleDetected=true;continue;}
                int depth=current.depth()+1; impacted.put(dependent,depth); queue.addLast(new NodeDepth(dependent,depth));
            }
        }
        return new ImpactResult(changedNode,impacted,cycleDetected,depthLimited);
    }
    private record NodeIdentity(ConfigurationNodeType type,UUID id,String externalReference) {
        static NodeIdentity of(ConfigurationNodeRef ref){return new NodeIdentity(ref.type(),ref.id(),ref.externalReference());}
    }
    private record NodeDepth(ConfigurationNodeRef node,int depth){}
    public record ImpactResult(ConfigurationNodeRef changedNode,Map<ConfigurationNodeRef,Integer> impactedNodes,
                               boolean cycleDetected,boolean depthLimited) {
        public ImpactResult { impactedNodes=Map.copyOf(impactedNodes); }
    }
}