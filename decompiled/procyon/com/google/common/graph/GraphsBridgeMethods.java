// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import java.util.Set;
import com.google.common.annotations.Beta;

@Beta
abstract class GraphsBridgeMethods
{
    public static <N> Graph<N> transitiveClosure(final Graph<N> graph) {
        return (Graph<N>)Graphs.transitiveClosure(graph);
    }
    
    public static <N> Set<N> reachableNodes(final Graph<N> graph, final N node) {
        return Graphs.reachableNodes(graph, node);
    }
}
