// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.concurrentutil.executor.thread;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import org.slf4j.LoggerFactory;
import ca.spottedleaf.concurrentutil.util.Priority;
import java.util.concurrent.locks.LockSupport;
import java.lang.invoke.VarHandle;
import org.slf4j.Logger;
import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;

public class PrioritisedQueueExecutorThread extends Thread implements PrioritisedExecutor
{
    private static final Logger LOGGER;
    protected final PrioritisedExecutor queue;
    protected volatile boolean threadShutdown;
    protected volatile boolean threadParked;
    protected static final VarHandle THREAD_PARKED_HANDLE;
    protected volatile boolean halted;
    protected final long spinWaitTimeNS;
    protected static final long DEFAULT_SPINWAIT_TIME = 100000L;
    
    public PrioritisedQueueExecutorThread(final PrioritisedExecutor queue) {
        this(queue, 100000L);
    }
    
    public PrioritisedQueueExecutorThread(final PrioritisedExecutor queue, final long spinWaitTimeNS) {
        this.queue = queue;
        this.spinWaitTimeNS = spinWaitTimeNS;
    }
    
    @Override
    public final void run() {
        try {
            this.begin();
            this.doRun();
        }
        finally {
            this.die();
        }
    }
    
    private boolean mainLoop() {
        this.pollTasks();
        final long spinWaitTimeNS = this.spinWaitTimeNS;
        if (spinWaitTimeNS > 0L) {
            final long start = System.nanoTime();
            final long deadline = start + spinWaitTimeNS;
            long sleepTime = Math.min(100000L, spinWaitTimeNS);
            while (true) {
                this.setParked();
                if (this.pollTasks()) {
                    this.unsetParked();
                    return true;
                }
                if (this.handleClose()) {
                    this.unsetParked();
                    return false;
                }
                Thread.interrupted();
                LockSupport.parkNanos("Short parking", sleepTime);
                this.unsetParked();
                if (this.pollTasks()) {
                    return true;
                }
                final long timeToDeadline = deadline - System.nanoTime();
                if (timeToDeadline <= 0L) {
                    break;
                }
                sleepTime = Math.min(timeToDeadline, sleepTime);
            }
        }
        this.setParked();
        if (this.pollTasks()) {
            this.unsetParked();
            return true;
        }
        if (this.handleClose()) {
            this.unsetParked();
            return false;
        }
        while (this.getThreadParkedVolatile()) {
            Thread.interrupted();
            LockSupport.park("Long parking");
        }
        return true;
    }
    
    private void doRun() {
        while (this.mainLoop()) {}
    }
    
    protected void begin() {
    }
    
    protected void die() {
    }
    
    protected boolean pollTasks() {
        boolean ret = false;
        while (!this.halted) {
            try {
                if (!this.queue.executeTask()) {
                    return ret;
                }
                ret = true;
            }
            catch (final Throwable throwable) {
                PrioritisedQueueExecutorThread.LOGGER.error("Exception thrown from prioritized runnable task in thread '" + this.getName(), throwable);
            }
        }
        return ret;
    }
    
    protected final boolean handleClose() {
        if (this.threadShutdown) {
            this.pollTasks();
            return true;
        }
        return false;
    }
    
    private boolean unsetParked() {
        return this.getThreadParkedVolatile() && this.compareAndExchangeThreadParkedVolatile(true, false);
    }
    
    private void setParked() {
        this.setThreadParkedVolatile(true);
    }
    
    public final boolean notifyTasks() {
        if (this.unsetParked()) {
            LockSupport.unpark(this);
            return true;
        }
        return false;
    }
    
    @Override
    public long getTotalTasksExecuted() {
        return this.queue.getTotalTasksExecuted();
    }
    
    @Override
    public long getTotalTasksScheduled() {
        return this.queue.getTotalTasksScheduled();
    }
    
    @Override
    public long generateNextSubOrder() {
        return this.queue.generateNextSubOrder();
    }
    
    @Override
    public boolean shutdown() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean isShutdown() {
        return false;
    }
    
    @Override
    public boolean executeTask() throws IllegalStateException {
        throw new IllegalStateException();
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
    public PrioritisedTask createTask(final Runnable task) {
        final PrioritisedTask queueTask = this.queue.createTask(task);
        return (PrioritisedTask)new PrioritisedQueueExecutorThread.WrappedTask(this, queueTask);
    }
    
    @Override
    public PrioritisedTask createTask(final Runnable task, final Priority priority) {
        final PrioritisedTask queueTask = this.queue.createTask(task, priority);
        return (PrioritisedTask)new PrioritisedQueueExecutorThread.WrappedTask(this, queueTask);
    }
    
    @Override
    public PrioritisedTask createTask(final Runnable task, final Priority priority, final long subOrder, final long stream) {
        final PrioritisedTask queueTask = this.queue.createTask(task, priority, subOrder, stream);
        return (PrioritisedTask)new PrioritisedQueueExecutorThread.WrappedTask(this, queueTask);
    }
    
    public boolean close(final boolean wait, final boolean killQueue) {
        final boolean ret = killQueue && this.queue.shutdown();
        this.threadShutdown = true;
        this.notifyTasks();
        if (wait) {
            boolean interrupted = false;
            while (this.isAlive()) {
                try {
                    this.join();
                }
                catch (final InterruptedException ex) {
                    interrupted = true;
                }
            }
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
        return ret;
    }
    
    public void halt(final boolean killQueue) {
        if (killQueue) {
            this.queue.shutdown();
        }
        this.threadShutdown = true;
        this.halted = true;
        this.notifyTasks();
    }
    
    protected final boolean getThreadParkedVolatile() {
        return PrioritisedQueueExecutorThread.THREAD_PARKED_HANDLE.getVolatile(this);
    }
    
    protected final boolean compareAndExchangeThreadParkedVolatile(final boolean expect, final boolean update) {
        return PrioritisedQueueExecutorThread.THREAD_PARKED_HANDLE.compareAndExchange(this, expect, update);
    }
    
    protected final void setThreadParkedVolatile(final boolean value) {
        PrioritisedQueueExecutorThread.THREAD_PARKED_HANDLE.setVolatile(this, value);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(PrioritisedQueueExecutorThread.class);
        THREAD_PARKED_HANDLE = ConcurrentUtil.getVarHandle(PrioritisedQueueExecutorThread.class, "threadParked", Boolean.TYPE);
    }
}
