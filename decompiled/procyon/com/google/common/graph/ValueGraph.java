// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import java.util.Optional;
import java.util.Set;
import com.google.common.annotations.Beta;

@Beta
public interface ValueGraph<N, V> extends BaseGraph<N>
{
    Set<N> nodes();
    
    Set<EndpointPair<N>> edges();
    
    Graph<N> asGraph();
    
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
    
    Optional<V> edgeValue(final N nodeU, final N nodeV);
    
    Optional<V> edgeValue(final EndpointPair<N> endpoints);
    
    V edgeValueOrDefault(final N nodeU, final N nodeV, final V defaultValue);
    
    V edgeValueOrDefault(final EndpointPair<N> endpoints, final V defaultValue);
    
    boolean equals(final Object object);
    
    int hashCode();
}
