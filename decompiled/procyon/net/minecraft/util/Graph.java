// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.Iterator;
import com.google.common.collect.ImmutableSet;
import java.util.function.Consumer;
import java.util.Set;
import java.util.Map;

public final class Graph
{
    private Graph() {
    }
    
    public static <T> boolean depthFirstSearch(final Map<T, Set<T>> graph, final Set<T> nonCyclicalNodes, final Set<T> pathSet, final Consumer<T> onNonCyclicalNodeFound, final T currentNode) {
        if (nonCyclicalNodes.contains(currentNode)) {
            return false;
        }
        if (pathSet.contains(currentNode)) {
            return true;
        }
        pathSet.add(currentNode);
        for (final T object : graph.getOrDefault((Object)currentNode, ImmutableSet.of())) {
            if (depthFirstSearch((Map<Object, Set<Object>>)graph, (Set<Object>)nonCyclicalNodes, (Set<Object>)pathSet, (Consumer<Object>)onNonCyclicalNodeFound, object)) {
                return true;
            }
        }
        pathSet.remove(currentNode);
        nonCyclicalNodes.add(currentNode);
        onNonCyclicalNodeFound.accept(currentNode);
        return false;
    }
}
