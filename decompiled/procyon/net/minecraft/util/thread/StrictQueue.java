// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.thread;

import java.util.Locale;
import com.google.common.collect.Queues;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Queue;

public interface StrictQueue<T extends Runnable>
{
    Runnable pop();
    
    boolean push(final T p0);
    
    boolean isEmpty();
    
    int size();
    
    public static final class FixedPriorityQueue implements StrictQueue<RunnableWithPriority>
    {
        private final Queue<Runnable>[] queues;
        private final AtomicInteger size;
        
        public FixedPriorityQueue(final int size) {
            this.size = new AtomicInteger();
            this.queues = new Queue[size];
            for (int i = 0; i < size; ++i) {
                this.queues[i] = (Queue<Runnable>)Queues.newConcurrentLinkedQueue();
            }
        }
        
        @Override
        public Runnable pop() {
            for (final Queue<Runnable> queue : this.queues) {
                final Runnable runnable = queue.poll();
                if (runnable != null) {
                    this.size.decrementAndGet();
                    return runnable;
                }
            }
            return null;
        }
        
        @Override
        public boolean push(final RunnableWithPriority task) {
            final int i = task.priority;
            if (i < this.queues.length && i >= 0) {
                this.queues[i].add(task);
                this.size.incrementAndGet();
                return true;
            }
            throw new IndexOutOfBoundsException(String.format(Locale.ROOT, "Priority %d not supported. Expected range [0-%d]", i, this.queues.length - 1));
        }
        
        @Override
        public boolean isEmpty() {
            return this.size.get() == 0;
        }
        
        @Override
        public int size() {
            return this.size.get();
        }
    }
    
    public static final class QueueStrictQueue implements StrictQueue<Runnable>
    {
        private final Queue<Runnable> queue;
        
        public QueueStrictQueue(final Queue<Runnable> queue) {
            this.queue = queue;
        }
        
        @Override
        public Runnable pop() {
            return this.queue.poll();
        }
        
        @Override
        public boolean push(final Runnable task) {
            return this.queue.add(task);
        }
        
        @Override
        public boolean isEmpty() {
            return this.queue.isEmpty();
        }
        
        @Override
        public int size() {
            return this.queue.size();
        }
    }
    
    record RunnableWithPriority(int priority, Runnable task) implements Runnable {
        @Override
        public void run() {
            this.task.run();
        }
    }
}
