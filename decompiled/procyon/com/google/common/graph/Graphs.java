// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.collect.Iterables;
import java.util.HashSet;
import java.util.Objects;
import java.util.Deque;
import java.util.Collection;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Map;
import com.google.common.collect.Maps;
import com.google.common.annotations.Beta;

@Beta
public final class Graphs extends GraphsBridgeMethods
{
    private Graphs() {
    }
    
    public static <N> boolean hasCycle(final Graph<N> graph) {
        final int numEdges = graph.edges().size();
        if (numEdges == 0) {
            return false;
        }
        if (!graph.isDirected() && numEdges >= graph.nodes().size()) {
            return true;
        }
        final Map<Object, Graphs.NodeVisitState> visitedNodes = (Map<Object, Graphs.NodeVisitState>)Maps.newHashMapWithExpectedSize(graph.nodes().size());
        for (final N node : graph.nodes()) {
            if (subgraphHasCycle(graph, visitedNodes, node)) {
                return true;
            }
        }
        return false;
    }
    
    public static boolean hasCycle(final Network<?, ?> network) {
        return (!network.isDirected() && network.allowsParallelEdges() && network.edges().size() > network.asGraph().edges().size()) || hasCycle(network.asGraph());
    }
    
    private static <N> boolean subgraphHasCycle(final Graph<N> graph, final Map<Object, Graphs.NodeVisitState> visitedNodes, final N startNode) {
        final Deque<Graphs.NodeAndRemainingSuccessors<N>> stack = new ArrayDeque<Graphs.NodeAndRemainingSuccessors<N>>();
        stack.addLast((Graphs.NodeAndRemainingSuccessors<N>)new Graphs.NodeAndRemainingSuccessors((Object)startNode));
        while (!stack.isEmpty()) {
            final Graphs.NodeAndRemainingSuccessors<N> top = stack.removeLast();
            final Graphs.NodeAndRemainingSuccessors<N> prev = stack.peekLast();
            stack.addLast(top);
            final N node = (N)top.node;
            final N previousNode = (N)((prev == null) ? null : prev.node);
            if (top.remainingSuccessors == null) {
                final Graphs.NodeVisitState state = visitedNodes.get(node);
                if (state == Graphs.NodeVisitState.COMPLETE) {
                    stack.removeLast();
                    continue;
                }
                if (state == Graphs.NodeVisitState.PENDING) {
                    return true;
                }
                visitedNodes.put(node, Graphs.NodeVisitState.PENDING);
                top.remainingSuccessors = new ArrayDeque(graph.successors(node));
            }
            if (!top.remainingSuccessors.isEmpty()) {
                final N nextNode = top.remainingSuccessors.remove();
                if (canTraverseWithoutReusingEdge(graph, nextNode, previousNode)) {
                    stack.addLast((Graphs.NodeAndRemainingSuccessors<N>)new Graphs.NodeAndRemainingSuccessors((Object)nextNode));
                    continue;
                }
            }
            stack.removeLast();
            visitedNodes.put(node, Graphs.NodeVisitState.COMPLETE);
        }
        return false;
    }
    
    private static boolean canTraverseWithoutReusingEdge(final Graph<?> graph, final Object nextNode, final Object previousNode) {
        return graph.isDirected() || !Objects.equals(previousNode, nextNode);
    }
    
    public static <N> ImmutableGraph<N> transitiveClosure(final Graph<N> graph) {
        final ImmutableGraph.Builder<N> transitiveClosure = GraphBuilder.from(graph).allowsSelfLoops(true).immutable();
        if (graph.isDirected()) {
            for (final N node : graph.nodes()) {
                for (final N reachableNode : reachableNodes(graph, node)) {
                    transitiveClosure.putEdge((Object)node, (Object)reachableNode);
                }
            }
        }
        else {
            final Set<N> visitedNodes = new HashSet<N>();
            for (final N node2 : graph.nodes()) {
                if (!visitedNodes.contains(node2)) {
                    final Set<N> reachableNodes = reachableNodes(graph, node2);
                    visitedNodes.addAll((Collection<? extends N>)reachableNodes);
                    int pairwiseMatch = 1;
                    for (final N nodeU : reachableNodes) {
                        for (final N nodeV : Iterables.limit(reachableNodes, pairwiseMatch++)) {
                            transitiveClosure.putEdge((Object)nodeU, (Object)nodeV);
                        }
                    }
                }
            }
        }
        return (ImmutableGraph<N>)transitiveClosure.build();
    }
    
    public static <N> ImmutableSet<N> reachableNodes(final Graph<N> graph, final N node) {
        Preconditions.checkArgument(graph.nodes().contains(node), "Node %s is not an element of this graph.", node);
        return ImmutableSet.copyOf((Iterable<? extends N>)Traverser.forGraph(graph).breadthFirst(node));
    }
    
    public static <N> Graph<N> transpose(final Graph<N> graph) {
        if (!graph.isDirected()) {
            return graph;
        }
        if (graph instanceof Graphs.TransposedGraph) {
            return Graphs.TransposedGraph.access$000((Graphs.TransposedGraph)graph);
        }
        return (Graph<N>)new Graphs.TransposedGraph((Graph)graph);
    }
    
    public static <N, V> ValueGraph<N, V> transpose(final ValueGraph<N, V> graph) {
        if (!graph.isDirected()) {
            return graph;
        }
        if (graph instanceof Graphs.TransposedValueGraph) {
            return Graphs.TransposedValueGraph.access$100((Graphs.TransposedValueGraph)graph);
        }
        return (ValueGraph<N, V>)new Graphs.TransposedValueGraph((ValueGraph)graph);
    }
    
    public static <N, E> Network<N, E> transpose(final Network<N, E> network) {
        if (!network.isDirected()) {
            return network;
        }
        if (network instanceof Graphs.TransposedNetwork) {
            return Graphs.TransposedNetwork.access$200((Graphs.TransposedNetwork)network);
        }
        return (Network<N, E>)new Graphs.TransposedNetwork((Network)network);
    }
    
    static <N> EndpointPair<N> transpose(final EndpointPair<N> endpoints) {
        if (endpoints.isOrdered()) {
            return (EndpointPair<N>)EndpointPair.ordered(endpoints.target(), endpoints.source());
        }
        return endpoints;
    }
    
    public static <N> MutableGraph<N> inducedSubgraph(final Graph<N> graph, final Iterable<? extends N> nodes) {
        final MutableGraph<N> subgraph = (nodes instanceof Collection) ? GraphBuilder.from(graph).expectedNodeCount(((Collection)nodes).size()).build() : GraphBuilder.from(graph).build();
        for (final N node : nodes) {
            subgraph.addNode(node);
        }
        for (final N node : subgraph.nodes()) {
            for (final N successorNode : graph.successors(node)) {
                if (subgraph.nodes().contains(successorNode)) {
                    subgraph.putEdge(node, successorNode);
                }
            }
        }
        return subgraph;
    }
    
    public static <N, V> MutableValueGraph<N, V> inducedSubgraph(final ValueGraph<N, V> graph, final Iterable<? extends N> nodes) {
        final MutableValueGraph<N, V> subgraph = (nodes instanceof Collection) ? ValueGraphBuilder.from((ValueGraph)graph).expectedNodeCount(((Collection)nodes).size()).build() : ValueGraphBuilder.from((ValueGraph)graph).build();
        for (final N node : nodes) {
            subgraph.addNode(node);
        }
        for (final N node : subgraph.nodes()) {
            for (final N successorNode : graph.successors(node)) {
                if (subgraph.nodes().contains(successorNode)) {
                    subgraph.putEdgeValue(node, successorNode, Objects.requireNonNull(graph.edgeValueOrDefault(node, successorNode, null)));
                }
            }
        }
        return subgraph;
    }
    
    public static <N, E> MutableNetwork<N, E> inducedSubgraph(final Network<N, E> network, final Iterable<? extends N> nodes) {
        final MutableNetwork<N, E> subgraph = (MutableNetwork<N, E>)((nodes instanceof Collection) ? NetworkBuilder.from((Network)network).expectedNodeCount(((Collection)nodes).size()).build() : NetworkBuilder.from((Network)network).build());
        for (final N node : nodes) {
            subgraph.addNode((Object)node);
        }
        for (final N node : subgraph.nodes()) {
            for (final E edge : network.outEdges(node)) {
                final N successorNode = (N)network.incidentNodes(edge).adjacentNode((Object)node);
                if (subgraph.nodes().contains(successorNode)) {
                    subgraph.addEdge((Object)node, (Object)successorNode, (Object)edge);
                }
            }
        }
        return subgraph;
    }
    
    public static <N> MutableGraph<N> copyOf(final Graph<N> graph) {
        final MutableGraph<N> copy = GraphBuilder.from(graph).expectedNodeCount(graph.nodes().size()).build();
        for (final N node : graph.nodes()) {
            copy.addNode(node);
        }
        for (final EndpointPair<N> edge : graph.edges()) {
            copy.putEdge((N)edge.nodeU(), (N)edge.nodeV());
        }
        return copy;
    }
    
    public static <N, V> MutableValueGraph<N, V> copyOf(final ValueGraph<N, V> graph) {
        final MutableValueGraph<N, V> copy = ValueGraphBuilder.from((ValueGraph)graph).expectedNodeCount(graph.nodes().size()).build();
        for (final N node : graph.nodes()) {
            copy.addNode(node);
        }
        for (final EndpointPair<N> edge : graph.edges()) {
            copy.putEdgeValue((N)edge.nodeU(), (N)edge.nodeV(), Objects.requireNonNull(graph.edgeValueOrDefault((N)edge.nodeU(), (N)edge.nodeV(), null)));
        }
        return copy;
    }
    
    public static <N, E> MutableNetwork<N, E> copyOf(final Network<N, E> network) {
        final MutableNetwork<N, E> copy = (MutableNetwork<N, E>)NetworkBuilder.from((Network)network).expectedNodeCount(network.nodes().size()).expectedEdgeCount(network.edges().size()).build();
        for (final N node : network.nodes()) {
            copy.addNode((Object)node);
        }
        for (final E edge : network.edges()) {
            final EndpointPair<N> endpointPair = network.incidentNodes(edge);
            copy.addEdge(endpointPair.nodeU(), endpointPair.nodeV(), (Object)edge);
        }
        return copy;
    }
    
    @CanIgnoreReturnValue
    static int checkNonNegative(final int value) {
        Preconditions.checkArgument(value >= 0, "Not true that %s is non-negative.", value);
        return value;
    }
    
    @CanIgnoreReturnValue
    static long checkNonNegative(final long value) {
        Preconditions.checkArgument(value >= 0L, "Not true that %s is non-negative.", value);
        return value;
    }
    
    @CanIgnoreReturnValue
    static int checkPositive(final int value) {
        Preconditions.checkArgument(value > 0, "Not true that %s is positive.", value);
        return value;
    }
    
    @CanIgnoreReturnValue
    static long checkPositive(final long value) {
        Preconditions.checkArgument(value > 0L, "Not true that %s is positive.", value);
        return value;
    }
}
