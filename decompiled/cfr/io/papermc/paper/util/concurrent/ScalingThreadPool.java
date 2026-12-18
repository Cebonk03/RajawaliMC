/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util.concurrent;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class ScalingThreadPool {
    private static transient /* synthetic */ String vkvbXflcBh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ScalingThreadPool() {
    }

    public static RejectedExecutionHandler defaultReEnqueuePolicy() {
        return ScalingThreadPool.reEnqueuePolicy(new ThreadPoolExecutor.AbortPolicy());
    }

    public static RejectedExecutionHandler reEnqueuePolicy(RejectedExecutionHandler original) {
        return new ReEnqueuePolicy(original);
    }

    public static <E> BlockingQueue<E> createUnboundedQueue() {
        return new Queue();
    }

    public static <E> BlockingQueue<E> createQueue(int capacity) {
        return new Queue(capacity);
    }

    private record ReEnqueuePolicy(RejectedExecutionHandler originalHandler) implements RejectedExecutionHandler
    {
        private static transient /* synthetic */ String vJoIqUKHXN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
            if (!executor.getQueue().add(r)) {
                this.originalHandler.rejectedExecution(r, executor);
            }
        }
    }

    private static final class Queue<E>
    extends LinkedBlockingQueue<E> {
        private final AtomicInteger idleThreads = new AtomicInteger(0);
        private static transient /* synthetic */ String ymaIZnOTmL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private Queue() {
        }

        private Queue(int capacity) {
            super(capacity);
        }

        @Override
        public boolean offer(E e) {
            return this.idleThreads.get() > 0 && super.offer(e);
        }

        @Override
        public E take() throws InterruptedException {
            this.idleThreads.incrementAndGet();
            try {
                Object e = super.take();
                return e;
            }
            finally {
                this.idleThreads.decrementAndGet();
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public E poll(long timeout, TimeUnit unit) throws InterruptedException {
            this.idleThreads.incrementAndGet();
            try {
                Object e = super.poll(timeout, unit);
                return e;
            }
            finally {
                this.idleThreads.decrementAndGet();
            }
        }

        @Override
        public boolean add(E e) {
            return super.offer(e);
        }
    }
}

