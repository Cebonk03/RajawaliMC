// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import com.google.common.collect.Queues;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Deque;
import com.google.common.collect.AbstractIterator;

public final class SequencedPriorityIterator<T> extends AbstractIterator<T>
{
    private static final int MIN_PRIO = Integer.MIN_VALUE;
    private Deque<T> highestPrioQueue;
    private int highestPrio;
    private final Int2ObjectMap<Deque<T>> queuesByPriority;
    
    public SequencedPriorityIterator() {
        this.highestPrioQueue = null;
        this.highestPrio = Integer.MIN_VALUE;
        this.queuesByPriority = new Int2ObjectOpenHashMap<Deque<T>>();
    }
    
    public void add(final T value, final int priority) {
        if (priority == this.highestPrio && this.highestPrioQueue != null) {
            this.highestPrioQueue.addLast(value);
        }
        else {
            final Deque<T> deque = this.queuesByPriority.computeIfAbsent(priority, i -> Queues.newArrayDeque());
            deque.addLast(value);
            if (priority >= this.highestPrio) {
                this.highestPrioQueue = deque;
                this.highestPrio = priority;
            }
        }
    }
    
    @Override
    protected T computeNext() {
        if (this.highestPrioQueue == null) {
            return this.endOfData();
        }
        final T object = this.highestPrioQueue.removeFirst();
        if (object == null) {
            return this.endOfData();
        }
        if (this.highestPrioQueue.isEmpty()) {
            this.switchCacheToNextHighestPrioQueue();
        }
        return object;
    }
    
    private void switchCacheToNextHighestPrioQueue() {
        int i = Integer.MIN_VALUE;
        Deque<T> deque = null;
        for (final Int2ObjectMap.Entry<Deque<T>> entry : Int2ObjectMaps.fastIterable(this.queuesByPriority)) {
            final Deque<T> deque2 = entry.getValue();
            final int intKey = entry.getIntKey();
            if (intKey > i && !deque2.isEmpty()) {
                i = intKey;
                deque = deque2;
                if (intKey == this.highestPrio - 1) {
                    break;
                }
                continue;
            }
        }
        this.highestPrio = i;
        this.highestPrioQueue = deque;
    }
}
