// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.node;

import java.util.Iterator;
import java.util.Queue;
import java.util.Collection;
import java.util.ArrayDeque;
import java.util.function.IntPredicate;

public final class ThreadNode extends AbstractNode
{
    private final String name;
    public String label;
    
    public ThreadNode(final String name) {
        this.name = name;
    }
    
    public String getThreadLabel() {
        return (this.label != null) ? this.label : this.name;
    }
    
    public String getThreadGroup() {
        return this.name;
    }
    
    public void setThreadLabel(final String label) {
        this.label = label;
    }
    
    public <T> void log(final StackTraceNode.Describer<T> describer, final T[] stack, final long time, final int window) {
        if (stack.length == 0) {
            return;
        }
        this.getTimeAccumulator(window).add(time);
        AbstractNode node = this;
        T previousElement = null;
        for (int offset = 0; offset < Math.min(ThreadNode.MAX_STACK_DEPTH, stack.length); ++offset) {
            final T element = stack[stack.length - 1 - offset];
            node = node.resolveChild(describer.describe(element, previousElement));
            node.getTimeAccumulator(window).add(time);
            previousElement = element;
        }
    }
    
    public boolean removeTimeWindowsRecursively(final IntPredicate predicate) {
        final Queue<AbstractNode> queue = new ArrayDeque<AbstractNode>();
        queue.add(this);
        while (!queue.isEmpty()) {
            final AbstractNode node = queue.remove();
            final Collection<StackTraceNode> children = node.getChildren();
            boolean needToProcessChildren = false;
            final Iterator<StackTraceNode> it = children.iterator();
            while (it.hasNext()) {
                final StackTraceNode child = it.next();
                final boolean windowsWereRemoved = child.removeTimeWindows(predicate);
                final boolean childIsNowEmpty = child.getTimeWindows().isEmpty();
                if (childIsNowEmpty) {
                    it.remove();
                }
                else {
                    if (!windowsWereRemoved) {
                        continue;
                    }
                    needToProcessChildren = true;
                }
            }
            if (needToProcessChildren) {
                queue.addAll((Collection<?>)children);
            }
        }
        this.removeTimeWindows(predicate);
        return this.getTimeWindows().isEmpty();
    }
}
