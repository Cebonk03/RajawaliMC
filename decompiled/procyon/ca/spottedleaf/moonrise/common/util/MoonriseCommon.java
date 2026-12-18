// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.util;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import com.mojang.logging.LogUtils;
import java.util.concurrent.TimeUnit;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.concurrentutil.numa.OSNuma;
import ca.spottedleaf.concurrentutil.executor.thread.BalancedPrioritisedThreadPool;
import org.slf4j.Logger;

public final class MoonriseCommon
{
    private static final Logger LOGGER;
    public static final long WORKER_QUEUE_HOLD_TIME = 20000000L;
    public static final BalancedPrioritisedThreadPool WORKER_POOL;
    public static final BalancedPrioritisedThreadPool.OrderedStreamGroup CLIENT_GROUP;
    public static final BalancedPrioritisedThreadPool.OrderedStreamGroup SERVER_GROUP;
    public static final long IO_QUEUE_HOLD_TIME = 25000000L;
    public static final BalancedPrioritisedThreadPool IO_POOL;
    public static final BalancedPrioritisedThreadPool.OrderedStreamGroup CLIENT_IO_GROUP;
    public static final BalancedPrioritisedThreadPool.OrderedStreamGroup SERVER_IO_GROUP;
    
    public static void adjustWorkerThreads(final int configWorkerThreads, final int configIoThreads) {
        int defaultWorkerThreads = OSNuma.getNativeInstance().getTotalCores() / 2;
        if (defaultWorkerThreads <= 4) {
            defaultWorkerThreads = ((defaultWorkerThreads <= 3) ? 1 : 2);
        }
        else {
            defaultWorkerThreads /= 2;
        }
        defaultWorkerThreads = Integer.getInteger(PlatformHooks.get().getBrand() + ".WorkerThreadCount", Integer.valueOf(defaultWorkerThreads));
        int workerThreads = configWorkerThreads;
        if (workerThreads <= 0) {
            workerThreads = defaultWorkerThreads;
        }
        final int ioThreads = Math.max(1, configIoThreads);
        MoonriseCommon.WORKER_POOL.adjustThreadCount(workerThreads);
        MoonriseCommon.IO_POOL.adjustThreadCount(ioThreads);
        MoonriseCommon.LOGGER.info(PlatformHooks.get().getBrand() + " is using " + workerThreads + " worker threads, " + ioThreads + " I/O threads");
    }
    
    public static void haltExecutors() {
        MoonriseCommon.WORKER_POOL.shutdown(false);
        MoonriseCommon.LOGGER.info("Awaiting termination of worker pool for up to 60s...");
        if (!MoonriseCommon.WORKER_POOL.join(TimeUnit.SECONDS.toMillis(60L))) {
            MoonriseCommon.LOGGER.error("Worker pool did not shut down in time!");
            MoonriseCommon.WORKER_POOL.halt(false);
        }
        MoonriseCommon.IO_POOL.shutdown(false);
        MoonriseCommon.LOGGER.info("Awaiting termination of I/O pool for up to 60s...");
        if (!MoonriseCommon.IO_POOL.join(TimeUnit.SECONDS.toMillis(60L))) {
            MoonriseCommon.LOGGER.error("I/O pool did not shut down in time!");
            MoonriseCommon.IO_POOL.halt(false);
        }
    }
    
    private MoonriseCommon() {
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        WORKER_POOL = new BalancedPrioritisedThreadPool(20000000L, new Consumer<Thread>() {
            private final AtomicInteger idGenerator = new AtomicInteger();
            
            @Override
            public void accept(final Thread thread) {
                thread.setDaemon(true);
                thread.setName(PlatformHooks.get().getBrand() + " Common Worker #" + this.idGenerator.getAndIncrement());
                thread.setUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler(this) {
                    @Override
                    public void uncaughtException(final Thread thread, final Throwable throwable) {
                        MoonriseCommon.LOGGER.error("Uncaught exception in thread " + thread.getName(), throwable);
                    }
                });
            }
        });
        CLIENT_GROUP = MoonriseCommon.WORKER_POOL.createOrderedStreamGroup();
        SERVER_GROUP = MoonriseCommon.WORKER_POOL.createOrderedStreamGroup();
        IO_POOL = new BalancedPrioritisedThreadPool(25000000L, new Consumer<Thread>() {
            private final AtomicInteger idGenerator = new AtomicInteger();
            
            @Override
            public void accept(final Thread thread) {
                thread.setDaemon(true);
                thread.setName(PlatformHooks.get().getBrand() + " I/O Worker #" + this.idGenerator.getAndIncrement());
                thread.setUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler(this) {
                    @Override
                    public void uncaughtException(final Thread thread, final Throwable throwable) {
                        MoonriseCommon.LOGGER.error("Uncaught exception in thread " + thread.getName(), throwable);
                    }
                });
            }
        });
        CLIENT_IO_GROUP = MoonriseCommon.IO_POOL.createOrderedStreamGroup();
        SERVER_IO_GROUP = MoonriseCommon.IO_POOL.createOrderedStreamGroup();
    }
}
