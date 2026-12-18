// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util.concurrent;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.RejectedExecutionHandler;

public final class ScalingThreadPool
{
    private ScalingThreadPool() {
    }
    
    public static RejectedExecutionHandler defaultReEnqueuePolicy() {
        return reEnqueuePolicy(new ThreadPoolExecutor.AbortPolicy());
    }
    
    public static RejectedExecutionHandler reEnqueuePolicy(final RejectedExecutionHandler original) {
        return new ReEnqueuePolicy(original);
    }
    
    public static <E> BlockingQueue<E> createUnboundedQueue() {
        return new Queue<E>();
    }
    
    public static <E> BlockingQueue<E> createQueue(final int capacity) {
        return new Queue<E>(capacity);
    }
    
    private static final class Queue<E> extends LinkedBlockingQueue<E>
    {
        private final AtomicInteger idleThreads;
        
        private Queue() {
            this.idleThreads = new AtomicInteger(0);
        }
        
        private Queue(final int capacity) {
            super(capacity);
            this.idleThreads = new AtomicInteger(0);
        }
        
        @Override
        public boolean offer(final E e) {
            return this.idleThreads.get() > 0 && super.offer(e);
        }
        
        @Override
        public E take() throws InterruptedException {
            this.idleThreads.incrementAndGet();
            try {
                return super.take();
            }
            finally {
                this.idleThreads.decrementAndGet();
            }
        }
        
        @Override
        public E poll(final long timeout, final TimeUnit unit) throws InterruptedException {
            this.idleThreads.incrementAndGet();
            try {
                return super.poll(timeout, unit);
            }
            finally {
                this.idleThreads.decrementAndGet();
            }
        }
        
        @Override
        public boolean add(final E e) {
            return super.offer(e);
        }
    }
    
    record ReEnqueuePolicy(RejectedExecutionHandler originalHandler) implements RejectedExecutionHandler {
        @Override
        public void rejectedExecution(final Runnable r, final ThreadPoolExecutor executor) {
            if (!executor.getQueue().add(r)) {
                this.originalHandler.rejectedExecution(r, executor);
            }
        }
    }
}
