// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor;

import me.lucko.spark.paper.common.util.SparkThreadFactory;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public enum MonitoringExecutor
{
    public static final ScheduledExecutorService INSTANCE;
    
    static {
        INSTANCE = Executors.newSingleThreadScheduledExecutor(r -> {
            final Thread thread = Executors.defaultThreadFactory().newThread(r);
            thread.setName("spark-monitoring-thread");
            thread.setUncaughtExceptionHandler(SparkThreadFactory.EXCEPTION_HANDLER);
            thread.setDaemon(true);
            return thread;
        });
    }
}
