// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.entrypoint.strategy;

import java.util.HashMap;
import java.util.HashSet;
import com.google.common.graph.GraphBuilder;
import java.util.Iterator;
import com.mojang.datafixers.util.Pair;
import com.google.common.graph.MutableGraph;
import java.util.Objects;
import java.util.ArrayList;
import com.google.common.base.Preconditions;
import java.util.ArrayDeque;
import java.util.Set;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.List;
import java.util.function.Consumer;
import com.google.common.graph.Graph;

public class JohnsonSimpleCycles<V>
{
    private Graph<V> graph;
    private Consumer<List<V>> cycleConsumer;
    private BiConsumer<V, V> cycleVertexSuccessorConsumer;
    private V[] iToV;
    private Map<V, Integer> vToI;
    private Set<V> blocked;
    private Map<V, Set<V>> bSets;
    private ArrayDeque<V> stack;
    private List<Set<V>> foundSCCs;
    private int index;
    private Map<V, Integer> vIndex;
    private Map<V, Integer> vLowlink;
    private ArrayDeque<V> path;
    private Set<V> pathSet;
    
    public JohnsonSimpleCycles(final Graph<V> graph) {
        this.cycleConsumer = null;
        this.cycleVertexSuccessorConsumer = null;
        this.iToV = null;
        this.vToI = null;
        this.blocked = null;
        this.bSets = null;
        this.stack = null;
        this.foundSCCs = null;
        this.index = 0;
        this.vIndex = null;
        this.vLowlink = null;
        this.path = null;
        this.pathSet = null;
        Preconditions.checkState(graph.isDirected(), (Object)"Graph must be directed");
        this.graph = graph;
    }
    
    public List<List<V>> findAndRemoveSimpleCycles() {
        final ArrayList obj;
        final List<List<V>> result = obj = new ArrayList();
        Objects.requireNonNull(obj);
        this.findSimpleCycles((Consumer<List<V>>)obj::add, (v, s) -> ((MutableGraph)this.graph).removeEdge(v, s));
        return result;
    }
    
    public void findSimpleCycles(final Consumer<List<V>> consumer, final BiConsumer<V, V> vertexSuccessorConsumer) {
        if (this.graph == null) {
            throw new IllegalArgumentException("Null graph.");
        }
        this.cycleVertexSuccessorConsumer = vertexSuccessorConsumer;
        this.initState(consumer);
        for (int startIndex = 0, size = this.graph.nodes().size(); startIndex < size; ++startIndex) {
            final Pair<Graph<V>, Integer> minSCCGResult = this.findMinSCSG(startIndex);
            if (minSCCGResult == null) {
                break;
            }
            startIndex = minSCCGResult.getSecond();
            final Graph<V> scg = minSCCGResult.getFirst();
            final V startV = this.toV(startIndex);
            for (final V v : scg.successors(startV)) {
                this.blocked.remove(v);
                this.getBSet(v).clear();
            }
            this.findCyclesInSCG(startIndex, startIndex, scg);
        }
        this.clearState();
    }
    
    private Pair<Graph<V>, Integer> findMinSCSG(final int startIndex) {
        this.initMinSCGState();
        final List<Set<V>> foundSCCs = this.findSCCS(startIndex);
        int minIndexFound = Integer.MAX_VALUE;
        Set<V> minSCC = null;
        for (final Set<V> scc : foundSCCs) {
            for (final V v : scc) {
                final int t = this.toI(v);
                if (t < minIndexFound) {
                    minIndexFound = t;
                    minSCC = scc;
                }
            }
        }
        if (minSCC == null) {
            return null;
        }
        final MutableGraph<V> dependencyGraph = GraphBuilder.directed().allowsSelfLoops(true).build();
        for (final V v2 : minSCC) {
            for (final V w : minSCC) {
                if (this.graph.hasEdgeConnecting(v2, w)) {
                    dependencyGraph.putEdge(v2, w);
                }
            }
        }
        final Pair<Graph<V>, Integer> result = (Pair<Graph<V>, Integer>)Pair.of(dependencyGraph, minIndexFound);
        this.clearMinSCCState();
        return result;
    }
    
    private List<Set<V>> findSCCS(final int startIndex) {
        for (final V v : this.graph.nodes()) {
            final int vI = this.toI(v);
            if (vI < startIndex) {
                continue;
            }
            if (this.vIndex.containsKey(v)) {
                continue;
            }
            this.getSCCs(startIndex, vI);
        }
        final List<Set<V>> result = this.foundSCCs;
        this.foundSCCs = null;
        return result;
    }
    
    private void getSCCs(final int startIndex, final int vertexIndex) {
        final V vertex = this.toV(vertexIndex);
        this.vIndex.put(vertex, this.index);
        this.vLowlink.put(vertex, this.index);
        ++this.index;
        this.path.push(vertex);
        this.pathSet.add(vertex);
        final Set<V> edges = this.graph.successors(vertex);
        for (final V successor : edges) {
            final int successorIndex = this.toI(successor);
            if (successorIndex < startIndex) {
                continue;
            }
            if (!this.vIndex.containsKey(successor)) {
                this.getSCCs(startIndex, successorIndex);
                this.vLowlink.put(vertex, Math.min(this.vLowlink.get(vertex), this.vLowlink.get(successor)));
            }
            else {
                if (!this.pathSet.contains(successor)) {
                    continue;
                }
                this.vLowlink.put(vertex, Math.min(this.vLowlink.get(vertex), this.vIndex.get(successor)));
            }
        }
        if (this.vLowlink.get(vertex).equals(this.vIndex.get(vertex))) {
            final Set<V> result = new HashSet<V>();
            V temp;
            do {
                temp = this.path.pop();
                this.pathSet.remove(temp);
                result.add(temp);
            } while (!vertex.equals(temp));
            if (result.size() == 1) {
                final V v = result.iterator().next();
                if (this.graph.edges().contains(vertex)) {
                    this.foundSCCs.add(result);
                }
            }
            else {
                this.foundSCCs.add(result);
            }
        }
    }
    
    private boolean findCyclesInSCG(final int startIndex, final int vertexIndex, final Graph<V> scg) {
        boolean foundCycle = false;
        final V vertex = this.toV(vertexIndex);
        this.stack.push(vertex);
        this.blocked.add(vertex);
        for (final V successor : scg.successors(vertex)) {
            final int successorIndex = this.toI(successor);
            if (successorIndex == startIndex) {
                final List<V> cycle = new ArrayList<V>(this.stack.size());
                final Iterator<V> descendingIterator = this.stack.descendingIterator();
                final List<V> obj = cycle;
                Objects.requireNonNull(obj);
                descendingIterator.forEachRemaining(obj::add);
                this.cycleConsumer.accept(cycle);
                this.cycleVertexSuccessorConsumer.accept(vertex, successor);
            }
            else {
                if (this.blocked.contains(successor)) {
                    continue;
                }
                final boolean gotCycle = this.findCyclesInSCG(startIndex, successorIndex, scg);
                foundCycle = (foundCycle || gotCycle);
            }
        }
        if (foundCycle) {
            this.unblock(vertex);
        }
        else {
            for (final V w : scg.successors(vertex)) {
                final Set<V> bSet = this.getBSet(w);
                bSet.add(vertex);
            }
        }
        this.stack.pop();
        return foundCycle;
    }
    
    private void unblock(final V vertex) {
        this.blocked.remove(vertex);
        final Set<V> bSet = this.getBSet(vertex);
        while (bSet.size() > 0) {
            final V w = bSet.iterator().next();
            bSet.remove(w);
            if (this.blocked.contains(w)) {
                this.unblock(w);
            }
        }
    }
    
    private void initState(final Consumer<List<V>> consumer) {
        this.cycleConsumer = consumer;
        this.iToV = (V[])this.graph.nodes().toArray();
        this.vToI = new HashMap<V, Integer>();
        this.blocked = new HashSet<V>();
        this.bSets = new HashMap<V, Set<V>>();
        this.stack = new ArrayDeque<V>();
        for (int i = 0; i < this.iToV.length; ++i) {
            this.vToI.put(this.iToV[i], i);
        }
    }
    
    private void clearState() {
        this.cycleConsumer = null;
        this.iToV = null;
        this.vToI = null;
        this.blocked = null;
        this.bSets = null;
        this.stack = null;
    }
    
    private void initMinSCGState() {
        this.index = 0;
        this.foundSCCs = new ArrayList<Set<V>>();
        this.vIndex = new HashMap<V, Integer>();
        this.vLowlink = new HashMap<V, Integer>();
        this.path = new ArrayDeque<V>();
        this.pathSet = new HashSet<V>();
    }
    
    private void clearMinSCCState() {
        this.index = 0;
        this.foundSCCs = null;
        this.vIndex = null;
        this.vLowlink = null;
        this.path = null;
        this.pathSet = null;
    }
    
    private Integer toI(final V vertex) {
        return this.vToI.get(vertex);
    }
    
    private V toV(final Integer i) {
        return this.iToV[i];
    }
    
    private Set<V> getBSet(final V v) {
        return this.bSets.computeIfAbsent(v, k -> new HashSet());
    }
}
