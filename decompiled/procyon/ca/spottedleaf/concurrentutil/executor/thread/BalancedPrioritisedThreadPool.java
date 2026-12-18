// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.executor.thread;

import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.concurrentutil.executor.queue.PrioritisedTaskQueue;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import org.slf4j.LoggerFactory;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import ca.spottedleaf.concurrentutil.util.TimeUtil;
import java.util.concurrent.atomic.AtomicLong;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.Arrays;
import java.util.function.Consumer;
import ca.spottedleaf.concurrentutil.list.COWArrayList;
import org.slf4j.Logger;

public final class BalancedPrioritisedThreadPool
{
    public static final long DEFAULT_GROUP_TIME_SLICE = 15000000L;
    private static final Logger LOGGER;
    private final COWArrayList<OrderedStreamGroup> groups;
    private final COWArrayList<WorkerThread> threads;
    private final COWArrayList<WorkerThread> aliveThreads;
    private final long groupTimeSliceNS;
    private final Consumer<Thread> threadModifier;
    private boolean shutdown;
    
    public BalancedPrioritisedThreadPool(final long groupTimeSliceNS, final Consumer<Thread> threadModifier) {
        this.groups = new COWArrayList<OrderedStreamGroup>(OrderedStreamGroup.class);
        this.threads = new COWArrayList<WorkerThread>(WorkerThread.class);
        this.aliveThreads = new COWArrayList<WorkerThread>(WorkerThread.class);
        this.groupTimeSliceNS = groupTimeSliceNS;
        this.threadModifier = threadModifier;
        if (threadModifier == null) {
            throw new NullPointerException("Thread factory may not be null");
        }
    }
    
    private void wakeupIdleThread() {
        for (final WorkerThread thread : this.threads.getArray()) {
            if (thread.notifyTasks()) {
                return;
            }
        }
    }
    
    public Thread[] getAliveThreads() {
        final WorkerThread[] threads = this.aliveThreads.getArray();
        return Arrays.copyOf(threads, threads.length, (Class<? extends Thread[]>)Thread[].class);
    }
    
    public Thread[] getCoreThreads() {
        final WorkerThread[] threads = this.threads.getArray();
        return Arrays.copyOf(threads, threads.length, (Class<? extends Thread[]>)Thread[].class);
    }
    
    public void halt(final boolean shutdownQueues) {
        synchronized (this) {
            this.shutdown = true;
        }
        if (shutdownQueues) {
            for (final OrderedStreamGroup group : this.groups.getArray()) {
                for (final OrderedStreamGroup.Queue queue : group.queues.getArray()) {
                    queue.shutdown();
                }
            }
        }
        for (final WorkerThread thread : this.threads.getArray()) {
            thread.halt(false);
        }
    }
    
    public boolean join(final long msToWait) {
        try {
            return this.join(msToWait, false);
        }
        catch (final InterruptedException ex) {
            throw new IllegalStateException(ex);
        }
    }
    
    public boolean joinInterruptable(final long msToWait) throws InterruptedException {
        return this.join(msToWait, true);
    }
    
    private boolean join(final long msToWait, final boolean interruptable) throws InterruptedException {
        synchronized (this) {
            if (!this.shutdown) {
                throw new IllegalStateException("Attempting to join on non-shutdown pool");
            }
        }
        final long nsToWait = TimeUnit.MILLISECONDS.toNanos(msToWait);
        final long start = System.nanoTime();
        final long deadline = start + nsToWait;
        boolean interrupted = false;
        try {
            for (final WorkerThread thread : this.aliveThreads.getArray()) {
                while (thread.isAlive()) {
                    try {
                        if (msToWait > 0L) {
                            final long current = System.nanoTime();
                            if (current - deadline >= 0L) {
                                return false;
                            }
                            thread.join(Duration.ofNanos(deadline - current));
                        }
                        else {
                            thread.join();
                        }
                    }
                    catch (final InterruptedException ex) {
                        if (interruptable) {
                            throw ex;
                        }
                        interrupted = true;
                    }
                }
            }
            return true;
        }
        finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    public void shutdown(final boolean wait) {
        synchronized (this) {
            this.shutdown = true;
        }
        for (final OrderedStreamGroup group : this.groups.getArray()) {
            for (final OrderedStreamGroup.Queue queue : group.queues.getArray()) {
                queue.shutdown();
            }
        }
        for (final WorkerThread thread : this.threads.getArray()) {
            thread.close(false, false);
        }
        if (wait) {
            this.join(0L);
        }
    }
    
    private void die(final WorkerThread thread) {
        this.aliveThreads.remove(thread);
    }
    
    public void adjustThreadCount(final int threads) {
        synchronized (this) {
            if (this.shutdown) {
                return;
            }
            final WorkerThread[] currentThreads = this.threads.getArray();
            if (threads == currentThreads.length) {
                return;
            }
            if (threads < currentThreads.length) {
                for (int i = 0, difference = currentThreads.length - threads; i < difference; ++i) {
                    final WorkerThread remove = currentThreads[currentThreads.length - i - 1];
                    remove.halt(false);
                    this.threads.remove(remove);
                }
            }
            else {
                for (int i = 0, difference = threads - currentThreads.length; i < difference; ++i) {
                    final WorkerThread thread = new WorkerThread();
                    this.threadModifier.accept(thread);
                    this.aliveThreads.add(thread);
                    this.threads.add(thread);
                    thread.start();
                }
            }
        }
        for (final WorkerThread thread2 : this.threads.getArray()) {
            thread2.notifyTasks();
        }
    }
    
    public OrderedStreamGroup createOrderedStreamGroup() {
        return this.createOrderedStreamGroup(new AtomicLong());
    }
    
    public OrderedStreamGroup createOrderedStreamGroup(final AtomicLong subOrderGenerate) {
        synchronized (this) {
            if (this.shutdown) {
                throw new IllegalStateException("Queue is shutdown");
            }
            final OrderedStreamGroup ret = new OrderedStreamGroup(subOrderGenerate);
            this.groups.add(ret);
            return ret;
        }
    }
    
    private static int compareGroup(final OrderedStreamGroup g1, final OrderedStreamGroup g2) {
        final int parallelismCompare = g1.currentParallelism - g2.currentParallelism;
        if (parallelismCompare != 0) {
            return parallelismCompare;
        }
        return TimeUtil.compareTimes(g1.lastRetrieved, g2.lastRetrieved);
    }
    
    private List<OrderedStreamGroup> findEligibleGroups() {
        final List<OrderedStreamGroup> nonEmpty = new ArrayList<OrderedStreamGroup>();
        for (final OrderedStreamGroup group : this.groups.getArray()) {
            if (group.hasAnyTasks()) {
                nonEmpty.add(group);
            }
        }
        return nonEmpty;
    }
    
    private OrderedStreamGroup obtainGroup0(final List<OrderedStreamGroup> groups, final long time) {
        OrderedStreamGroup ret = null;
        for (final OrderedStreamGroup group : groups) {
            if (ret == null || compareGroup(group, ret) < 0) {
                ret = group;
            }
        }
        if (ret != null) {
            ret.lastRetrieved = time;
            final OrderedStreamGroup orderedStreamGroup = ret;
            ++orderedStreamGroup.currentParallelism;
            return ret;
        }
        return ret;
    }
    
    private OrderedStreamGroup obtainGroup(final long time) {
        final List<OrderedStreamGroup> groups = this.findEligibleGroups();
        synchronized (this) {
            return this.obtainGroup0(groups, time);
        }
    }
    
    private void returnGroup(final OrderedStreamGroup group) {
        synchronized (this) {
            --group.currentParallelism;
        }
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(BalancedPrioritisedThreadPool.class);
    }
    
    public final class OrderedStreamGroup
    {
        private final AtomicLong subOrderGenerator;
        private final COWArrayList<Queue> queues;
        private int currentParallelism;
        private long lastRetrieved;
        
        public OrderedStreamGroup(final AtomicLong subOrderGenerator) {
            this.queues = new COWArrayList<Queue>(Queue.class);
            this.lastRetrieved = System.nanoTime();
            this.subOrderGenerator = subOrderGenerator;
        }
        
        public boolean hasAnyTasks() {
            for (final Queue queue : this.queues.getArray()) {
                if (queue.wrapped.peekFirst() != null) {
                    return true;
                }
            }
            return false;
        }
        
        public boolean executeTask() {
            while (true) {
                final PrioritisedExecutor.PrioritisedTask task = this.peekTask();
                if (task == null) {
                    return false;
                }
                if (task.execute()) {
                    return true;
                }
            }
        }
        
        public PrioritisedExecutor.PrioritisedTask peekTask() {
            PrioritisedExecutor.PrioritisedTask highestTask = null;
            PrioritisedExecutor.PriorityState highestPriority = null;
            for (final Queue wrapper : this.queues.getArray()) {
                final PrioritisedTaskQueue queue = wrapper.wrapped;
                PrioritisedExecutor.PriorityState state = null;
                PrioritisedExecutor.PrioritisedTask first;
                while ((first = queue.peekFirst()) != null && (state = first.getPriorityState()) == null) {}
                if (first != null) {
                    if (highestPriority == null || state.compareTo(highestPriority) < 0) {
                        highestTask = first;
                        highestPriority = state;
                    }
                }
                else if (queue.isShutdown() && queue.hasNoScheduledTasks()) {
                    this.queues.remove(wrapper);
                }
            }
            return highestTask;
        }
        
        public Queue createExecutor() {
            synchronized (BalancedPrioritisedThreadPool.this) {
                if (BalancedPrioritisedThreadPool.this.shutdown) {
                    throw new IllegalStateException("Queue is shutdown");
                }
                final Queue ret = new Queue(this.subOrderGenerator);
                this.queues.add(ret);
                return ret;
            }
        }
        
        public final class Queue implements PrioritisedExecutor
        {
            private final PrioritisedTaskQueue wrapped;
            private volatile boolean halt;
            private final AtomicLong executors;
            
            public Queue(final AtomicLong subOrderGenerator) {
                this.executors = new AtomicLong();
                this.wrapped = new PrioritisedTaskQueue(subOrderGenerator);
            }
            
            public void halt() {
                this.halt = true;
                OrderedStreamGroup.this.queues.remove(this);
            }
            
            public boolean isActive() {
                if (this.halt) {
                    return this.executors.get() > 0L;
                }
                return !this.isShutdown() || !this.wrapped.hasNoScheduledTasks();
            }
            
            @Override
            public long getTotalTasksScheduled() {
                return this.wrapped.getTotalTasksScheduled();
            }
            
            @Override
            public long getTotalTasksExecuted() {
                return this.wrapped.getTotalTasksExecuted();
            }
            
            @Override
            public long generateNextSubOrder() {
                return this.wrapped.generateNextSubOrder();
            }
            
            @Override
            public boolean shutdown() {
                return this.wrapped.shutdown();
            }
            
            @Override
            public boolean isShutdown() {
                return this.wrapped.isShutdown();
            }
            
            @Override
            public PrioritisedTask createTask(final Runnable task) {
                return this.createTask(task, Priority.NORMAL);
            }
            
            @Override
            public PrioritisedTask createTask(final Runnable task, final Priority priority) {
                return this.createTask(task, priority, this.generateNextSubOrder(), 0L);
            }
            
            @Override
            public PrioritisedTask createTask(final Runnable task, final Priority priority, final long subOrder, final long stream) {
                return (PrioritisedTask)new Queue.Task(this, this.wrapped.createTask(() -> {
                    this.executors.getAndIncrement();
                    try {
                        task.run();
                    }
                    finally {
                        this.executors.getAndDecrement();
                    }
                }, priority, subOrder, stream));
            }
            
            @Override
            public PrioritisedTask queueTask(final Runnable task) {
                final PrioritisedTask ret = this.createTask(task);
                ret.queue();
                return ret;
            }
            
            @Override
            public PrioritisedTask queueTask(final Runnable task, final Priority priority) {
                final PrioritisedTask ret = this.createTask(task, priority);
                ret.queue();
                return ret;
            }
            
            @Override
            public PrioritisedTask queueTask(final Runnable task, final Priority priority, final long subOrder, final long stream) {
                final PrioritisedTask ret = this.createTask(task, priority, subOrder, stream);
                ret.queue();
                return ret;
            }
            
            @Override
            public boolean executeTask() {
                return this.wrapped.executeTask();
            }
        }
    }
    
    private final class WorkerThread extends PrioritisedQueueExecutorThread
    {
        public WorkerThread() {
            super((PrioritisedExecutor)null);
        }
        
        @Override
        protected void die() {
            BalancedPrioritisedThreadPool.this.die(this);
        }
        
        @Override
        protected boolean pollTasks() {
            boolean ret = false;
            while (!this.halted) {
                final OrderedStreamGroup group = BalancedPrioritisedThreadPool.this.obtainGroup(System.nanoTime());
                if (group == null) {
                    return ret;
                }
                final long deadline = System.nanoTime() + BalancedPrioritisedThreadPool.this.groupTimeSliceNS;
                do {
                    try {
                        if (this.halted) {
                            break;
                        }
                        if (!group.executeTask()) {
                            break;
                        }
                        ret = true;
                    }
                    catch (final Throwable throwable) {
                        BalancedPrioritisedThreadPool.LOGGER.error("Exception thrown from thread '" + this.getName(), throwable);
                    }
                } while (System.nanoTime() - deadline <= 0L);
                BalancedPrioritisedThreadPool.this.returnGroup(group);
            }
            return ret;
        }
    }
}
