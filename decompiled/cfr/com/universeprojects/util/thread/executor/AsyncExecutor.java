/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.executor;

import com.universeprojects.util.collection.queue.ObjectArrayFIFOQueue;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Util;

public final class AsyncExecutor
implements Runnable {
    private static final VarHandle PARKED_HANDLE;
    private final ObjectArrayFIFOQueue<Runnable> taskQueue = new ObjectArrayFIFOQueue();
    private volatile boolean parked = false;
    private final Thread workerThread;
    private volatile boolean shutdown = false;
    private static transient /* synthetic */ String iRBWJMHdtH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static boolean shouldResync() {
        return Thread.currentThread() instanceof AsyncThread;
    }

    public AsyncExecutor(String threadName) {
        this.workerThread = new AsyncThread(this, threadName);
        this.workerThread.setPriority(4);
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
        catch (InterruptedException interruptedException) {
            // empty catch block
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void join(long millis) throws InterruptedException {
        this.shutdown = true;
        ObjectArrayFIFOQueue<Runnable> objectArrayFIFOQueue = this.taskQueue;
        synchronized (objectArrayFIFOQueue) {
            this.taskQueue.clear();
        }
        LockSupport.unpark(this.workerThread);
        this.workerThread.join(millis);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void submit(Runnable task) {
        ObjectArrayFIFOQueue<Runnable> objectArrayFIFOQueue = this.taskQueue;
        synchronized (objectArrayFIFOQueue) {
            this.taskQueue.enqueue(task);
            if (PARKED_HANDLE.get(this)) {
                LockSupport.unpark(this.workerThread);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void run() {
        while (this.hasMoreTasks()) {
            try {
                Runnable task;
                ObjectArrayFIFOQueue<Runnable> objectArrayFIFOQueue = this.taskQueue;
                synchronized (objectArrayFIFOQueue) {
                    task = this.taskQueue.dequeue();
                }
                if (task != null) {
                    task.run();
                    continue;
                }
                objectArrayFIFOQueue = this.taskQueue;
                synchronized (objectArrayFIFOQueue) {
                    if (!this.taskQueue.isEmpty()) {
                        continue;
                    }
                    PARKED_HANDLE.setVolatile(this, true);
                }
                if (this.hasMoreTasks()) {
                    LockSupport.park();
                }
                PARKED_HANDLE.setVolatile(this, false);
            }
            catch (Exception ex) {
                MinecraftServer.LOGGER.error("Failed to execute async job for thread {}", (Object)this.workerThread.getName(), (Object)ex);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean hasMoreTasks() {
        ObjectArrayFIFOQueue<Runnable> objectArrayFIFOQueue = this.taskQueue;
        synchronized (objectArrayFIFOQueue) {
            return !this.shutdown || !this.taskQueue.isEmpty();
        }
    }

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            PARKED_HANDLE = lookup.findVarHandle(AsyncExecutor.class, "parked", Boolean.TYPE);
        }
        catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static final class AsyncThread
    extends Thread {
        private static transient /* synthetic */ String tDtBIZCEdS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public AsyncThread(Runnable task, String threadName) {
            super(task, threadName);
        }
    }
}

