// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import java.util.Set;
import com.google.common.annotations.Beta;
import com.google.errorprone.annotations.DoNotMock;

@DoNotMock("Use GraphBuilder to create a real instance")
@Beta
public interface Graph<N> extends BaseGraph<N>
{
    Set<N> nodes();
    
    Set<EndpointPair<N>> edges();
    
    boolean isDirected();
    
    boolean allowsSelfLoops();
    
    ElementOrder<N> nodeOrder();
    
    ElementOrder<N> incidentEdgeOrder();
    
    Set<N> adjacentNodes(final N node);
    
    Set<N> predecessors(final N node);
    
    Set<N> successors(final N node);
    
    Set<EndpointPair<N>> incidentEdges(final N node);
    
    int degree(final N node);
    
    int inDegree(final N node);
    
    int outDegree(final N node);
    
    boolean hasEdgeConnecting(final N nodeU, final N nodeV);
    
    boolean hasEdgeConnecting(final EndpointPair<N> endpoints);
    
    boolean equals(final Object object);
    
    int hashCode();
}
