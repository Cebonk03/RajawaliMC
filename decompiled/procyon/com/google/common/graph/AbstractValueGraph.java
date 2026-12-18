// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import java.util.Set;
import com.google.common.collect.Maps;
import java.util.Objects;
import java.util.Map;
import java.util.Optional;
import com.google.common.annotations.Beta;

@Beta
public abstract class AbstractValueGraph<N, V> extends AbstractBaseGraph<N> implements ValueGraph<N, V>
{
    @Override
    public Graph<N> asGraph() {
        return (Graph<N>)new AbstractValueGraph.AbstractValueGraph$1(this);
    }
    
    @Override
    public Optional<V> edgeValue(final N nodeU, final N nodeV) {
        return Optional.ofNullable(this.edgeValueOrDefault(nodeU, nodeV, null));
    }
    
    @Override
    public Optional<V> edgeValue(final EndpointPair<N> endpoints) {
        return Optional.ofNullable(this.edgeValueOrDefault(endpoints, null));
    }
    
    @Override
    public final boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (!(obj instanceof ValueGraph)) {
            return false;
        }
        final ValueGraph<?, ?> other = (ValueGraph<?, ?>)obj;
        return this.isDirected() == other.isDirected() && this.nodes().equals(other.nodes()) && edgeValueMap((ValueGraph<Object, Object>)this).equals(edgeValueMap(other));
    }
    
    @Override
    public final int hashCode() {
        return edgeValueMap((ValueGraph<Object, Object>)this).hashCode();
    }
    
    @Override
    public String toString() {
        return "isDirected: " + this.isDirected() + ", allowsSelfLoops: " + this.allowsSelfLoops() + ", nodes: " + this.nodes() + ", edges: " + edgeValueMap((ValueGraph<Object, Object>)this);
    }
    
    private static <N, V> Map<EndpointPair<N>, V> edgeValueMap(final ValueGraph<N, V> graph) {
        return Maps.asMap(graph.edges(), edge -> Objects.requireNonNull((Object)graph.edgeValueOrDefault(edge.nodeU(), edge.nodeV(), null)));
    }
}
