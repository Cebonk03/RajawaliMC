// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import com.google.common.math.IntMath;
import java.util.Set;
import java.util.Iterator;
import com.google.common.base.Preconditions;

abstract class AbstractBaseGraph<N> implements BaseGraph<N>
{
    protected long edgeCount() {
        long degreeSum = 0L;
        for (final N node : this.nodes()) {
            degreeSum += this.degree(node);
        }
        Preconditions.checkState((degreeSum & 0x1L) == 0x0L);
        return degreeSum >>> 1;
    }
    
    @Override
    public Set<EndpointPair<N>> edges() {
        return (Set<EndpointPair<N>>)new AbstractBaseGraph.AbstractBaseGraph$1(this);
    }
    
    @Override
    public ElementOrder<N> incidentEdgeOrder() {
        return ElementOrder.unordered();
    }
    
    @Override
    public Set<EndpointPair<N>> incidentEdges(final N node) {
        Preconditions.checkNotNull(node);
        Preconditions.checkArgument(this.nodes().contains(node), "Node %s is not an element of this graph.", node);
        final IncidentEdgeSet<N> incident = (IncidentEdgeSet<N>)new AbstractBaseGraph.AbstractBaseGraph$2(this, (BaseGraph)this, (Object)node);
        return this.nodeInvalidatableSet((Set<EndpointPair<N>>)incident, node);
    }
    
    @Override
    public int degree(final N node) {
        if (this.isDirected()) {
            return IntMath.saturatedAdd(this.predecessors(node).size(), this.successors(node).size());
        }
        final Set<N> neighbors = this.adjacentNodes(node);
        final int selfLoopCount = (this.allowsSelfLoops() && neighbors.contains(node)) ? 1 : 0;
        return IntMath.saturatedAdd(neighbors.size(), selfLoopCount);
    }
    
    @Override
    public int inDegree(final N node) {
        return this.isDirected() ? this.predecessors(node).size() : this.degree(node);
    }
    
    @Override
    public int outDegree(final N node) {
        return this.isDirected() ? this.successors(node).size() : this.degree(node);
    }
    
    @Override
    public boolean hasEdgeConnecting(final N nodeU, final N nodeV) {
        Preconditions.checkNotNull(nodeU);
        Preconditions.checkNotNull(nodeV);
        return this.nodes().contains(nodeU) && this.successors(nodeU).contains(nodeV);
    }
    
    @Override
    public boolean hasEdgeConnecting(final EndpointPair<N> endpoints) {
        Preconditions.checkNotNull(endpoints);
        if (!this.isOrderingCompatible(endpoints)) {
            return false;
        }
        final N nodeU = (N)endpoints.nodeU();
        final N nodeV = (N)endpoints.nodeV();
        return this.nodes().contains(nodeU) && this.successors(nodeU).contains(nodeV);
    }
    
    protected final void validateEndpoints(final EndpointPair<?> endpoints) {
        Preconditions.checkNotNull(endpoints);
        Preconditions.checkArgument(this.isOrderingCompatible(endpoints), (Object)"Mismatch: endpoints' ordering is not compatible with directionality of the graph");
    }
    
    protected final boolean isOrderingCompatible(final EndpointPair<?> endpoints) {
        return endpoints.isOrdered() == this.isDirected();
    }
    
    protected final <T> Set<T> nodeInvalidatableSet(final Set<T> set, final N node) {
        return InvalidatableSet.of(set, () -> this.nodes().contains(node), () -> String.format("Node %s that was used to generate this set is no longer in the graph.", node));
    }
    
    protected final <T> Set<T> nodePairInvalidatableSet(final Set<T> set, final N nodeU, final N nodeV) {
        return InvalidatableSet.of(set, () -> this.nodes().contains(nodeU) && this.nodes().contains(nodeV), () -> String.format("Node %s or node %s that were used to generate this set are no longer in the graph.", nodeU, nodeV));
    }
}
