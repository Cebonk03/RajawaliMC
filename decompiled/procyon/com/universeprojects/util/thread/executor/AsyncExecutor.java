// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.thread.executor;

import java.lang.invoke.MethodHandles;
import net.minecraft.server.MinecraftServer;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.util.Util;
import com.universeprojects.util.collection.queue.ObjectArrayFIFOQueue;
import java.lang.invoke.VarHandle;

public final class AsyncExecutor implements Runnable
{
    private static final VarHandle PARKED_HANDLE;
    private final ObjectArrayFIFOQueue<Runnable> taskQueue;
    private volatile boolean parked;
    private final Thread workerThread;
    private volatile boolean shutdown;
    
    public static boolean shouldResync() {
        return Thread.currentThread() instanceof AsyncThread;
    }
    
    public AsyncExecutor(final String threadName) {
        this.taskQueue = new ObjectArrayFIFOQueue<Runnable>();
        this.parked = false;
        this.shutdown = false;
        (this.workerThread = new AsyncThread(this, threadName)).setPriority(4);
        this.workerThread.setDaemon(false);
        this.workerThread.setUncaughtExceptionHandler(Util::onThreadException);
    }
    
    public void start() {
        this.workerThread.start();
    }
    
    public void shutdown() {
        if (!this.workerThread.isAlive()) {
            return;
        }
        try {
            this.join(3000L);
        }
        catch (final InterruptedException ex) {}
    }
    
    public void join(final long millis) throws InterruptedException {
        this.shutdown = true;
        synchronized (this.taskQueue) {
            this.taskQueue.clear();
        }
        LockSupport.unpark(this.workerThread);
        this.workerThread.join(millis);
    }
    
    public void submit(final Runnable task) {
        synchronized (this.taskQueue) {
            this.taskQueue.enqueue(task);
            if (AsyncExecutor.PARKED_HANDLE.get(this)) {
                LockSupport.unpark(this.workerThread);
            }
        }
    }
    
    @Override
    public void run() {
        while (this.hasMoreTasks()) {
            try {
                final Runnable task;
                synchronized (this.taskQueue) {
                    task = this.taskQueue.dequeue();
                }
                if (task != null) {
                    task.run();
                }
                else {
                    synchronized (this.taskQueue) {
                        if (!this.taskQueue.isEmpty()) {
                            continue;
                        }
                        AsyncExecutor.PARKED_HANDLE.setVolatile(this, true);
                    }
                    if (this.hasMoreTasks()) {
                        LockSupport.park();
                    }
                    AsyncExecutor.PARKED_HANDLE.setVolatile(this, false);
                }
            }
            catch (final Exception ex) {
                MinecraftServer.LOGGER.error("Failed to execute async job for thread {}", this.workerThread.getName(), ex);
            }
        }
    }
    
    private boolean hasMoreTasks() {
        synchronized (this.taskQueue) {
            return !this.shutdown || !this.taskQueue.isEmpty();
        }
    }
    
    static {
        try {
            final MethodHandles.Lookup lookup = MethodHandles.lookup();
            PARKED_HANDLE = lookup.findVarHandle(AsyncExecutor.class, "parked", Boolean.TYPE);
        }
        catch (final ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    
    public static final class AsyncThread extends Thread
    {
        public AsyncThread(final Runnable task, final String threadName) {
            super(task, threadName);
        }
    }
}
