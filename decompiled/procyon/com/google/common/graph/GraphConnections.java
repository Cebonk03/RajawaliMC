// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Iterator;
import java.util.Set;

interface GraphConnections<N, V>
{
    Set<N> adjacentNodes();
    
    Set<N> predecessors();
    
    Set<N> successors();
    
    Iterator<EndpointPair<N>> incidentEdgeIterator(final N thisNode);
    
    V value(final N node);
    
    void removePredecessor(final N node);
    
    @CanIgnoreReturnValue
    V removeSuccessor(final N node);
    
    void addPredecessor(final N node, final V value);
    
    @CanIgnoreReturnValue
    V addSuccessor(final N node, final V value);
}
