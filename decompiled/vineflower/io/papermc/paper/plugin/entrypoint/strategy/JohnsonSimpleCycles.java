package io.papermc.paper.plugin.entrypoint.strategy;

import com.google.common.base.Preconditions;
import com.google.common.graph.Graph;
import com.google.common.graph.GraphBuilder;
import com.google.common.graph.MutableGraph;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class JohnsonSimpleCycles<V> {
   private Graph<V> graph;
   private Consumer<List<V>> cycleConsumer = null;
   private BiConsumer<V, V> cycleVertexSuccessorConsumer = null;
   private V[] iToV = null;
   private Map<V, Integer> vToI = null;
   private Set<V> blocked = null;
   private Map<V, Set<V>> bSets = null;
   private ArrayDeque<V> stack = null;
   private List<Set<V>> foundSCCs = null;
   private int index = 0;
   private Map<V, Integer> vIndex = null;
   private Map<V, Integer> vLowlink = null;
   private ArrayDeque<V> path = null;
   private Set<V> pathSet = null;

   public JohnsonSimpleCycles(Graph<V> graph) {
      Preconditions.checkState(graph.isDirected(), "Graph must be directed");
      this.graph = graph;
   }

   public List<List<V>> findAndRemoveSimpleCycles() {
      List<List<V>> result = new ArrayList<>();
      this.findSimpleCycles(result::add, (v, s) -> ((MutableGraph)this.graph).removeEdge(v, s));
      return result;
   }

   public void findSimpleCycles(Consumer<List<V>> consumer, BiConsumer<V, V> vertexSuccessorConsumer) {
      if (this.graph == null) {
         throw new IllegalArgumentException("Null graph.");
      }

      this.cycleVertexSuccessorConsumer = vertexSuccessorConsumer;
      this.initState(consumer);
      int startIndex = 0;

      for (int size = this.graph.nodes().size(); startIndex < size; startIndex++) {
         Pair<Graph<V>, Integer> minSCCGResult = this.findMinSCSG(startIndex);
         if (minSCCGResult == null) {
            break;
         }

         startIndex = minSCCGResult.getSecond();
         Graph<V> scg = minSCCGResult.getFirst();
         V startV = this.toV(startIndex);

         for (V v : scg.successors(startV)) {
            this.blocked.remove(v);
            this.getBSet(v).clear();
         }

         this.findCyclesInSCG(startIndex, startIndex, scg);
      }

      this.clearState();
   }

   private Pair<Graph<V>, Integer> findMinSCSG(int startIndex) {
      this.initMinSCGState();
      List<Set<V>> foundSCCs = this.findSCCS(startIndex);
      int minIndexFound = Integer.MAX_VALUE;
      Set<V> minSCC = null;

      for (Set<V> scc : foundSCCs) {
         for (V v : scc) {
            int t = this.toI(v);
            if (t < minIndexFound) {
               minIndexFound = t;
               minSCC = scc;
            }
         }
      }

      if (minSCC == null) {
         return null;
      }

      MutableGraph<V> dependencyGraph = GraphBuilder.directed().allowsSelfLoops(true).build();

      for (V v : minSCC) {
         for (V w : minSCC) {
            if (this.graph.hasEdgeConnecting(v, w)) {
               dependencyGraph.putEdge(v, w);
            }
         }
      }

      Pair<Graph<V>, Integer> result = Pair.of(dependencyGraph, minIndexFound);
      this.clearMinSCCState();
      return result;
   }

   private List<Set<V>> findSCCS(int startIndex) {
      for (V v : this.graph.nodes()) {
         int vI = this.toI(v);
         if (vI >= startIndex && !this.vIndex.containsKey(v)) {
            this.getSCCs(startIndex, vI);
         }
      }

      List<Set<V>> result = this.foundSCCs;
      this.foundSCCs = null;
      return result;
   }

   private void getSCCs(int startIndex, int vertexIndex) {
      V vertex = this.toV(vertexIndex);
      this.vIndex.put(vertex, this.index);
      this.vLowlink.put(vertex, this.index);
      this.index++;
      this.path.push(vertex);
      this.pathSet.add(vertex);

      for (V successor : this.graph.successors(vertex)) {
         int successorIndex = this.toI(successor);
         if (successorIndex >= startIndex) {
            if (!this.vIndex.containsKey(successor)) {
               this.getSCCs(startIndex, successorIndex);
               this.vLowlink.put(vertex, Math.min(this.vLowlink.get(vertex), this.vLowlink.get(successor)));
            } else if (this.pathSet.contains(successor)) {
               this.vLowlink.put(vertex, Math.min(this.vLowlink.get(vertex), this.vIndex.get(successor)));
            }
         }
      }

      if (this.vLowlink.get(vertex).equals(this.vIndex.get(vertex))) {
         Set<V> result = new HashSet<>();

         V temp;
         do {
            temp = this.path.pop();
            this.pathSet.remove(temp);
            result.add(temp);
         } while (!vertex.equals(temp));

         if (result.size() == 1) {
            V v = result.iterator().next();
            if (this.graph.edges().contains(vertex)) {
               this.foundSCCs.add(result);
            }
         } else {
            this.foundSCCs.add(result);
         }
      }
   }

   private boolean findCyclesInSCG(int startIndex, int vertexIndex, Graph<V> scg) {
      boolean foundCycle = false;
      V vertex = this.toV(vertexIndex);
      this.stack.push(vertex);
      this.blocked.add(vertex);

      for (V successor : scg.successors(vertex)) {
         int successorIndex = this.toI(successor);
         if (successorIndex == startIndex) {
            List<V> cycle = new ArrayList<>(this.stack.size());
            this.stack.descendingIterator().forEachRemaining(cycle::add);
            this.cycleConsumer.accept(cycle);
            this.cycleVertexSuccessorConsumer.accept(vertex, successor);
         } else if (!this.blocked.contains(successor)) {
            boolean gotCycle = this.findCyclesInSCG(startIndex, successorIndex, scg);
            foundCycle = foundCycle || gotCycle;
         }
      }

      if (foundCycle) {
         this.unblock(vertex);
      } else {
         for (V w : scg.successors(vertex)) {
            Set<V> bSet = this.getBSet(w);
            bSet.add(vertex);
         }
      }

      this.stack.pop();
      return foundCycle;
   }

   private void unblock(V vertex) {
      this.blocked.remove(vertex);
      Set<V> bSet = this.getBSet(vertex);

      while (bSet.size() > 0) {
         V w = bSet.iterator().next();
         bSet.remove(w);
         if (this.blocked.contains(w)) {
            this.unblock(w);
         }
      }
   }

   private void initState(Consumer<List<V>> consumer) {
      this.cycleConsumer = consumer;
      this.iToV = (V[])this.graph.nodes().toArray();
      this.vToI = new HashMap<>();
      this.blocked = new HashSet<>();
      this.bSets = new HashMap<>();
      this.stack = new ArrayDeque<>();

      for (int i = 0; i < this.iToV.length; i++) {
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
      this.foundSCCs = new ArrayList<>();
      this.vIndex = new HashMap<>();
      this.vLowlink = new HashMap<>();
      this.path = new ArrayDeque<>();
      this.pathSet = new HashSet<>();
   }

   private void clearMinSCCState() {
      this.index = 0;
      this.foundSCCs = null;
      this.vIndex = null;
      this.vLowlink = null;
      this.path = null;
      this.pathSet = null;
   }

   private Integer toI(V vertex) {
      return this.vToI.get(vertex);
   }

   private V toV(Integer i) {
      return this.iToV[i];
   }

   private Set<V> getBSet(V v) {
      return this.bSets.computeIfAbsent(v, k -> new HashSet<>());
   }
}
