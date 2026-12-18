// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.util;

import me.lucko.spark.paper.common.util.log.SparkStaticLogger;
import java.util.logging.Level;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ThreadFactory;

public class SparkThreadFactory implements ThreadFactory
{
    public static final Thread.UncaughtExceptionHandler EXCEPTION_HANDLER;
    private static final AtomicInteger poolNumber;
    private final AtomicInteger threadNumber;
    private final String namePrefix;
    
    public SparkThreadFactory() {
        this.threadNumber = new AtomicInteger(1);
        this.namePrefix = "spark-worker-pool-" + SparkThreadFactory.poolNumber.getAndIncrement() + "-thread-";
    }
    
    @Override
    public Thread newThread(final Runnable r) {
        final Thread t = new Thread(r, this.namePrefix + this.threadNumber.getAndIncrement());
        t.setUncaughtExceptionHandler(SparkThreadFactory.EXCEPTION_HANDLER);
        t.setDaemon(true);
        return t;
    }
    
    static {
        EXCEPTION_HANDLER = ((t, e) -> SparkStaticLogger.log(Level.SEVERE, "Uncaught exception thrown by thread " + t.getName(), e));
        poolNumber = new AtomicInteger(1);
    }
}
