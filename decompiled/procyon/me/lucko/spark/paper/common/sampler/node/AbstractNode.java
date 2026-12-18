// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.node;

import java.util.Iterator;
import java.util.function.Function;
import java.util.Collection;
import me.lucko.spark.paper.common.sampler.window.ProtoTimeEncoder;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.IntPredicate;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.Map;

public abstract class AbstractNode
{
    protected static final int MAX_STACK_DEPTH;
    private final Map<StackTraceNode.Description, StackTraceNode> children;
    private final Map<Integer, LongAdder> times;
    
    public AbstractNode() {
        this.children = new ConcurrentHashMap<StackTraceNode.Description, StackTraceNode>();
        this.times = new ConcurrentHashMap<Integer, LongAdder>();
    }
    
    protected LongAdder getTimeAccumulator(final int window) {
        LongAdder adder = this.times.get(window);
        if (adder == null) {
            adder = new LongAdder();
            this.times.put(window, adder);
        }
        return adder;
    }
    
    public Set<Integer> getTimeWindows() {
        return this.times.keySet();
    }
    
    public boolean removeTimeWindows(final IntPredicate predicate) {
        final Set<Integer> keySet = this.times.keySet();
        Objects.requireNonNull(predicate);
        return keySet.removeIf(predicate::test);
    }
    
    public double[] encodeTimesForProto(final ProtoTimeEncoder encoder) {
        return encoder.encode((Map)this.times);
    }
    
    public Collection<StackTraceNode> getChildren() {
        return this.children.values();
    }
    
    protected StackTraceNode resolveChild(final StackTraceNode.Description description) {
        final StackTraceNode result = this.children.get(description);
        if (result != null) {
            return result;
        }
        return this.children.computeIfAbsent(description, StackTraceNode::new);
    }
    
    public void merge(final AbstractNode other) {
        other.times.forEach((key, value) -> this.getTimeAccumulator(key).add(value.longValue()));
        for (final Map.Entry<StackTraceNode.Description, StackTraceNode> child : other.children.entrySet()) {
            this.resolveChild(child.getKey()).merge(child.getValue());
        }
    }
    
    static {
        MAX_STACK_DEPTH = Integer.getInteger("spark.maxStackDepth", 300);
    }
}
