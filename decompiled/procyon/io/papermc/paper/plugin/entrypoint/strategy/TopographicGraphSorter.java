// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.strategy;

import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Deque;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import com.google.common.graph.Graph;

public final class TopographicGraphSorter
{
    public static <N> List<N> sortGraph(final Graph<N> graph) throws PluginGraphCycleException {
        final List<N> sorted = new ArrayList<N>();
        final Deque<N> roots = new ArrayDeque<N>();
        final Object2IntMap<N> nonRoots = new Object2IntOpenHashMap<N>();
        for (final N node : graph.nodes()) {
            final int degree = graph.inDegree(node);
            if (degree == 0) {
                roots.add(node);
            }
            else {
                nonRoots.put(node, degree);
            }
        }
        N next;
        while ((next = roots.poll()) != null) {
            for (final N successor : graph.successors(next)) {
                final int newInDegree = nonRoots.removeInt(successor) - 1;
                if (newInDegree == 0) {
                    roots.add(successor);
                }
                else {
                    nonRoots.put(successor, newInDegree);
                }
            }
            sorted.add(next);
        }
        if (!nonRoots.isEmpty()) {
            throw new GraphCycleException();
        }
        return sorted;
    }
    
    public static final class GraphCycleException extends RuntimeException
    {
    }
}
