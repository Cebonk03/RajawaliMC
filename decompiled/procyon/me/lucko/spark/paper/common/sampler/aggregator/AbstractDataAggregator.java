// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.aggregator;

import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import java.util.function.Function;
import java.util.concurrent.ConcurrentHashMap;
import me.lucko.spark.paper.common.sampler.ThreadGrouper;
import me.lucko.spark.paper.common.sampler.node.ThreadNode;
import java.util.Map;

public abstract class AbstractDataAggregator implements DataAggregator
{
    protected final Map<String, ThreadNode> threadData;
    protected final ThreadGrouper threadGrouper;
    protected final boolean ignoreSleeping;
    
    protected AbstractDataAggregator(final ThreadGrouper threadGrouper, final boolean ignoreSleeping) {
        this.threadData = new ConcurrentHashMap<String, ThreadNode>();
        this.threadGrouper = threadGrouper;
        this.ignoreSleeping = ignoreSleeping;
    }
    
    protected ThreadNode getNode(final String group) {
        final ThreadNode node = this.threadData.get(group);
        if (node != null) {
            return node;
        }
        return this.threadData.computeIfAbsent(group, ThreadNode::new);
    }
    
    @Override
    public void pruneData(final IntPredicate timeWindowPredicate) {
        this.threadData.values().removeIf(node -> node.removeTimeWindowsRecursively(timeWindowPredicate));
    }
    
    @Override
    public List<ThreadNode> exportData() {
        final List<ThreadNode> data = new ArrayList<ThreadNode>(this.threadData.values());
        for (final ThreadNode node : data) {
            node.setThreadLabel(this.threadGrouper.getLabel(node.getThreadGroup()));
        }
        return data;
    }
    
    protected static boolean isSleeping(final String clazz, final String method) {
        return (clazz.equals("java.lang.Thread") && method.equals("yield")) || (clazz.equals("jdk.internal.misc.Unsafe") && method.equals("park")) || (clazz.equals("sun.misc.Unsafe") && method.equals("park"));
    }
}
