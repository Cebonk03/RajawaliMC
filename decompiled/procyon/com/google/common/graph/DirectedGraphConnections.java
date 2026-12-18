// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import java.util.concurrent.atomic.AtomicBoolean;
import com.google.common.collect.Iterators;
import com.google.common.collect.AbstractIterator;
import com.google.common.collect.UnmodifiableIterator;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.Set;
import java.util.Iterator;
import com.google.common.collect.ImmutableList;
import com.google.common.base.Function;
import java.util.HashMap;
import java.util.ArrayList;
import com.google.common.base.Preconditions;
import java.util.List;
import java.util.Map;

final class DirectedGraphConnections<N, V> implements GraphConnections<N, V>
{
    private static final Object PRED;
    private final Map<N, Object> adjacentNodeValues;
    private final List<DirectedGraphConnections.NodeConnection<N>> orderedNodeConnections;
    private int predecessorCount;
    private int successorCount;
    
    private DirectedGraphConnections(final Map<N, Object> adjacentNodeValues, final List<DirectedGraphConnections.NodeConnection<N>> orderedNodeConnections, final int predecessorCount, final int successorCount) {
        this.adjacentNodeValues = Preconditions.checkNotNull(adjacentNodeValues);
        this.orderedNodeConnections = orderedNodeConnections;
        this.predecessorCount = Graphs.checkNonNegative(predecessorCount);
        this.successorCount = Graphs.checkNonNegative(successorCount);
        Preconditions.checkState(predecessorCount <= adjacentNodeValues.size() && successorCount <= adjacentNodeValues.size());
    }
    
    static <N, V> DirectedGraphConnections<N, V> of(final ElementOrder<N> incidentEdgeOrder) {
        final int initialCapacity = 4;
        List<DirectedGraphConnections.NodeConnection<N>> orderedNodeConnections = null;
        switch (incidentEdgeOrder.type()) {
            case UNORDERED: {
                orderedNodeConnections = null;
                break;
            }
            case STABLE: {
                orderedNodeConnections = new ArrayList<DirectedGraphConnections.NodeConnection<N>>();
                break;
            }
            default: {
                throw new AssertionError(incidentEdgeOrder.type());
            }
        }
        return new DirectedGraphConnections<N, V>(new HashMap<N, Object>(initialCapacity, 1.0f), orderedNodeConnections, 0, 0);
    }
    
    static <N, V> DirectedGraphConnections<N, V> ofImmutable(final N thisNode, final Iterable<EndpointPair<N>> incidentEdges, final Function<N, V> successorNodeToValueFn) {
        Preconditions.checkNotNull(thisNode);
        Preconditions.checkNotNull(successorNodeToValueFn);
        final Map<N, Object> adjacentNodeValues = new HashMap<N, Object>();
        final ImmutableList.Builder<DirectedGraphConnections.NodeConnection<N>> orderedNodeConnectionsBuilder = ImmutableList.builder();
        int predecessorCount = 0;
        int successorCount = 0;
        for (final EndpointPair<N> incidentEdge : incidentEdges) {
            if (incidentEdge.nodeU().equals(thisNode) && incidentEdge.nodeV().equals(thisNode)) {
                adjacentNodeValues.put(thisNode, new DirectedGraphConnections.PredAndSucc((Object)successorNodeToValueFn.apply(thisNode)));
                orderedNodeConnectionsBuilder.add((DirectedGraphConnections.NodeConnection<N>)new DirectedGraphConnections.NodeConnection.Pred((Object)thisNode));
                orderedNodeConnectionsBuilder.add((DirectedGraphConnections.NodeConnection<N>)new DirectedGraphConnections.NodeConnection.Succ((Object)thisNode));
                ++predecessorCount;
                ++successorCount;
            }
            else if (incidentEdge.nodeV().equals(thisNode)) {
                final N predecessor = (N)incidentEdge.nodeU();
                final Object existingValue = adjacentNodeValues.put(predecessor, DirectedGraphConnections.PRED);
                if (existingValue != null) {
                    adjacentNodeValues.put(predecessor, new DirectedGraphConnections.PredAndSucc(existingValue));
                }
                orderedNodeConnectionsBuilder.add((DirectedGraphConnections.NodeConnection<N>)new DirectedGraphConnections.NodeConnection.Pred((Object)predecessor));
                ++predecessorCount;
            }
            else {
                Preconditions.checkArgument(incidentEdge.nodeU().equals(thisNode));
                final N successor = (N)incidentEdge.nodeV();
                final V value = successorNodeToValueFn.apply(successor);
                final Object existingValue2 = adjacentNodeValues.put(successor, value);
                if (existingValue2 != null) {
                    Preconditions.checkArgument(existingValue2 == DirectedGraphConnections.PRED);
                    adjacentNodeValues.put(successor, new DirectedGraphConnections.PredAndSucc((Object)value));
                }
                orderedNodeConnectionsBuilder.add((DirectedGraphConnections.NodeConnection<N>)new DirectedGraphConnections.NodeConnection.Succ((Object)successor));
                ++successorCount;
            }
        }
        return new DirectedGraphConnections<N, V>(adjacentNodeValues, orderedNodeConnectionsBuilder.build(), predecessorCount, successorCount);
    }
    
    @Override
    public Set<N> adjacentNodes() {
        if (this.orderedNodeConnections == null) {
            return Collections.unmodifiableSet((Set<? extends N>)this.adjacentNodeValues.keySet());
        }
        return (Set<N>)new DirectedGraphConnections.DirectedGraphConnections$1(this);
    }
    
    @Override
    public Set<N> predecessors() {
        return new AbstractSet<N>() {
            @Override
            public UnmodifiableIterator<N> iterator() {
                if (DirectedGraphConnections.this.orderedNodeConnections == null) {
                    final Iterator<Map.Entry<N, Object>> entries = DirectedGraphConnections.this.adjacentNodeValues.entrySet().iterator();
                    return new AbstractIterator<N>() {
                        @Override
                        protected N computeNext() {
                            while (entries.hasNext()) {
                                final Map.Entry<N, Object> entry = entries.next();
                                if (isPredecessor(entry.getValue())) {
                                    return entry.getKey();
                                }
                            }
                            return this.endOfData();
                        }
                    };
                }
                final Iterator<DirectedGraphConnections.NodeConnection<N>> nodeConnections = DirectedGraphConnections.this.orderedNodeConnections.iterator();
                return new AbstractIterator<N>() {
                    @Override
                    protected N computeNext() {
                        while (nodeConnections.hasNext()) {
                            final DirectedGraphConnections.NodeConnection<N> nodeConnection = (DirectedGraphConnections.NodeConnection<N>)nodeConnections.next();
                            if (nodeConnection instanceof DirectedGraphConnections.NodeConnection.Pred) {
                                return (N)nodeConnection.node;
                            }
                        }
                        return this.endOfData();
                    }
                };
            }
            
            @Override
            public int size() {
                return DirectedGraphConnections.this.predecessorCount;
            }
            
            @Override
            public boolean contains(final Object obj) {
                return isPredecessor(DirectedGraphConnections.this.adjacentNodeValues.get(obj));
            }
        };
    }
    
    @Override
    public Set<N> successors() {
        return new AbstractSet<N>() {
            @Override
            public UnmodifiableIterator<N> iterator() {
                if (DirectedGraphConnections.this.orderedNodeConnections == null) {
                    final Iterator<Map.Entry<N, Object>> entries = DirectedGraphConnections.this.adjacentNodeValues.entrySet().iterator();
                    return new AbstractIterator<N>() {
                        @Override
                        protected N computeNext() {
                            while (entries.hasNext()) {
                                final Map.Entry<N, Object> entry = entries.next();
                                if (isSuccessor(entry.getValue())) {
                                    return entry.getKey();
                                }
                            }
                            return this.endOfData();
                        }
                    };
                }
                final Iterator<DirectedGraphConnections.NodeConnection<N>> nodeConnections = DirectedGraphConnections.this.orderedNodeConnections.iterator();
                return new AbstractIterator<N>() {
                    @Override
                    protected N computeNext() {
                        while (nodeConnections.hasNext()) {
                            final DirectedGraphConnections.NodeConnection<N> nodeConnection = (DirectedGraphConnections.NodeConnection<N>)nodeConnections.next();
                            if (nodeConnection instanceof DirectedGraphConnections.NodeConnection.Succ) {
                                return (N)nodeConnection.node;
                            }
                        }
                        return this.endOfData();
                    }
                };
            }
            
            @Override
            public int size() {
                return DirectedGraphConnections.this.successorCount;
            }
            
            @Override
            public boolean contains(final Object obj) {
                return isSuccessor(DirectedGraphConnections.this.adjacentNodeValues.get(obj));
            }
        };
    }
    
    @Override
    public Iterator<EndpointPair<N>> incidentEdgeIterator(final N thisNode) {
        Preconditions.checkNotNull(thisNode);
        Iterator<EndpointPair<N>> resultWithDoubleSelfLoop;
        if (this.orderedNodeConnections == null) {
            resultWithDoubleSelfLoop = Iterators.concat(Iterators.transform(this.predecessors().iterator(), predecessor -> EndpointPair.ordered(predecessor, thisNode)), Iterators.transform(this.successors().iterator(), successor -> EndpointPair.ordered(thisNode, successor)));
        }
        else {
            resultWithDoubleSelfLoop = Iterators.transform(this.orderedNodeConnections.iterator(), connection -> {
                if (connection instanceof DirectedGraphConnections.NodeConnection.Succ) {
                    return EndpointPair.ordered(thisNode, connection.node);
                }
                else {
                    return EndpointPair.ordered(connection.node, thisNode);
                }
            });
        }
        final AtomicBoolean alreadySeenSelfLoop = new AtomicBoolean(false);
        return (Iterator<EndpointPair<N>>)new DirectedGraphConnections.DirectedGraphConnections$4(this, (Iterator)resultWithDoubleSelfLoop, alreadySeenSelfLoop);
    }
    
    @Override
    public V value(final N node) {
        Preconditions.checkNotNull(node);
        final Object value = this.adjacentNodeValues.get(node);
        if (value == DirectedGraphConnections.PRED) {
            return null;
        }
        if (value instanceof DirectedGraphConnections.PredAndSucc) {
            return (V)DirectedGraphConnections.PredAndSucc.access$600((DirectedGraphConnections.PredAndSucc)value);
        }
        return (V)value;
    }
    
    @Override
    public void removePredecessor(final N node) {
        Preconditions.checkNotNull(node);
        final Object previousValue = this.adjacentNodeValues.get(node);
        boolean removedPredecessor;
        if (previousValue == DirectedGraphConnections.PRED) {
            this.adjacentNodeValues.remove(node);
            removedPredecessor = true;
        }
        else if (previousValue instanceof DirectedGraphConnections.PredAndSucc) {
            this.adjacentNodeValues.put(node, DirectedGraphConnections.PredAndSucc.access$600((DirectedGraphConnections.PredAndSucc)previousValue));
            removedPredecessor = true;
        }
        else {
            removedPredecessor = false;
        }
        if (removedPredecessor) {
            Graphs.checkNonNegative(--this.predecessorCount);
            if (this.orderedNodeConnections != null) {
                this.orderedNodeConnections.remove(new DirectedGraphConnections.NodeConnection.Pred((Object)node));
            }
        }
    }
    
    @Override
    public V removeSuccessor(final Object node) {
        Preconditions.checkNotNull(node);
        final Object previousValue = this.adjacentNodeValues.get(node);
        Object removedValue;
        if (previousValue == null || previousValue == DirectedGraphConnections.PRED) {
            removedValue = null;
        }
        else if (previousValue instanceof DirectedGraphConnections.PredAndSucc) {
            this.adjacentNodeValues.put((N)node, DirectedGraphConnections.PRED);
            removedValue = DirectedGraphConnections.PredAndSucc.access$600((DirectedGraphConnections.PredAndSucc)previousValue);
        }
        else {
            this.adjacentNodeValues.remove(node);
            removedValue = previousValue;
        }
        if (removedValue != null) {
            Graphs.checkNonNegative(--this.successorCount);
            if (this.orderedNodeConnections != null) {
                this.orderedNodeConnections.remove(new DirectedGraphConnections.NodeConnection.Succ(node));
            }
        }
        return (V)((removedValue == null) ? null : removedValue);
    }
    
    @Override
    public void addPredecessor(final N node, final V unused) {
        final Object previousValue = this.adjacentNodeValues.put(node, DirectedGraphConnections.PRED);
        boolean addedPredecessor;
        if (previousValue == null) {
            addedPredecessor = true;
        }
        else if (previousValue instanceof DirectedGraphConnections.PredAndSucc) {
            this.adjacentNodeValues.put(node, previousValue);
            addedPredecessor = false;
        }
        else if (previousValue != DirectedGraphConnections.PRED) {
            this.adjacentNodeValues.put(node, new DirectedGraphConnections.PredAndSucc(previousValue));
            addedPredecessor = true;
        }
        else {
            addedPredecessor = false;
        }
        if (addedPredecessor) {
            Graphs.checkPositive(++this.predecessorCount);
            if (this.orderedNodeConnections != null) {
                this.orderedNodeConnections.add((DirectedGraphConnections.NodeConnection<N>)new DirectedGraphConnections.NodeConnection.Pred((Object)node));
            }
        }
    }
    
    @Override
    public V addSuccessor(final N node, final V value) {
        final Object previousValue = this.adjacentNodeValues.put(node, value);
        Object previousSuccessor;
        if (previousValue == null) {
            previousSuccessor = null;
        }
        else if (previousValue instanceof DirectedGraphConnections.PredAndSucc) {
            this.adjacentNodeValues.put(node, new DirectedGraphConnections.PredAndSucc((Object)value));
            previousSuccessor = DirectedGraphConnections.PredAndSucc.access$600((DirectedGraphConnections.PredAndSucc)previousValue);
        }
        else if (previousValue == DirectedGraphConnections.PRED) {
            this.adjacentNodeValues.put(node, new DirectedGraphConnections.PredAndSucc((Object)value));
            previousSuccessor = null;
        }
        else {
            previousSuccessor = previousValue;
        }
        if (previousSuccessor == null) {
            Graphs.checkPositive(++this.successorCount);
            if (this.orderedNodeConnections != null) {
                this.orderedNodeConnections.add((DirectedGraphConnections.NodeConnection<N>)new DirectedGraphConnections.NodeConnection.Succ((Object)node));
            }
        }
        return (V)((previousSuccessor == null) ? null : previousSuccessor);
    }
    
    private static boolean isPredecessor(final Object value) {
        return value == DirectedGraphConnections.PRED || value instanceof DirectedGraphConnections.PredAndSucc;
    }
    
    private static boolean isSuccessor(final Object value) {
        return value != DirectedGraphConnections.PRED && value != null;
    }
    
    static {
        PRED = new Object();
    }
}
