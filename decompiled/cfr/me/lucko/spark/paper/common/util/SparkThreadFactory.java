/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.util;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import me.lucko.spark.paper.common.util.log.SparkStaticLogger;

public class SparkThreadFactory
implements ThreadFactory {
    public static final Thread.UncaughtExceptionHandler EXCEPTION_HANDLER = (t, e) -> SparkStaticLogger.log(Level.SEVERE, "Uncaught exception thrown by thread " + t.getName(), e);
    private static final AtomicInteger poolNumber = new AtomicInteger(1);
    private final AtomicInteger threadNumber = new AtomicInteger(1);
    private final String namePrefix = "spark-worker-pool-" + poolNumber.getAndIncrement() + "-thread-";
    private static transient /* synthetic */ String LFxCIiTnpp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Thread newThread(Runnable r) {
        Thread t = new Thread(r, this.namePrefix + this.threadNumber.getAndIncrement());
        t.setUncaughtExceptionHandler(EXCEPTION_HANDLER);
        t.setDaemon(true);
        return t;
    }
}

