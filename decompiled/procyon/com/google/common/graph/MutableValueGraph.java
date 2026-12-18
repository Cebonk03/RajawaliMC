// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.annotations.Beta;

@Beta
public interface MutableValueGraph<N, V> extends ValueGraph<N, V>
{
    @CanIgnoreReturnValue
    boolean addNode(final N node);
    
    @CanIgnoreReturnValue
    V putEdgeValue(final N nodeU, final N nodeV, final V value);
    
    @CanIgnoreReturnValue
    V putEdgeValue(final EndpointPair<N> endpoints, final V value);
    
    @CanIgnoreReturnValue
    boolean removeNode(final N node);
    
    @CanIgnoreReturnValue
    V removeEdge(final N nodeU, final N nodeV);
    
    @CanIgnoreReturnValue
    V removeEdge(final EndpointPair<N> endpoints);
}
