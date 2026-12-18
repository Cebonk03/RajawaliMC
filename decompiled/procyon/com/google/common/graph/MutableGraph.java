// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.annotations.Beta;

@Beta
public interface MutableGraph<N> extends Graph<N>
{
    @CanIgnoreReturnValue
    boolean addNode(final N node);
    
    @CanIgnoreReturnValue
    boolean putEdge(final N nodeU, final N nodeV);
    
    @CanIgnoreReturnValue
    boolean putEdge(final EndpointPair<N> endpoints);
    
    @CanIgnoreReturnValue
    boolean removeNode(final N node);
    
    @CanIgnoreReturnValue
    boolean removeEdge(final N nodeU, final N nodeV);
    
    @CanIgnoreReturnValue
    boolean removeEdge(final EndpointPair<N> endpoints);
}
