/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.aggregator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntPredicate;
import me.lucko.spark.paper.common.sampler.ThreadGrouper;
import me.lucko.spark.paper.common.sampler.aggregator.DataAggregator;
import me.lucko.spark.paper.common.sampler.node.ThreadNode;

public abstract class AbstractDataAggregator
implements DataAggregator {
    protected final Map<String, ThreadNode> threadData = new ConcurrentHashMap<String, ThreadNode>();
    protected final ThreadGrouper threadGrouper;
    protected final boolean ignoreSleeping;

    protected AbstractDataAggregator(ThreadGrouper threadGrouper, boolean ignoreSleeping) {
        this.threadGrouper = threadGrouper;
        this.ignoreSleeping = ignoreSleeping;
    }

    protected ThreadNode getNode(String group) {
        ThreadNode node = this.threadData.get(group);
        if (node != null) {
            return node;
        }
        return this.threadData.computeIfAbsent(group, ThreadNode::new);
    }

    @Override
    public void pruneData(IntPredicate timeWindowPredicate) {
        this.threadData.values().removeIf(node -> node.removeTimeWindowsRecursively(timeWindowPredicate));
    }

    @Override
    public List<ThreadNode> exportData() {
        ArrayList<ThreadNode> data = new ArrayList<ThreadNode>(this.threadData.values());
        for (ThreadNode node : data) {
            node.setThreadLabel(this.threadGrouper.getLabel(node.getThreadGroup()));
        }
        return data;
    }

    protected static boolean isSleeping(String clazz, String method) {
        return clazz.equals("java.lang.Thread") && method.equals("yield") || clazz.equals("jdk.internal.misc.Unsafe") && method.equals("park") || clazz.equals("sun.misc.Unsafe") && method.equals("park");
    }
}

