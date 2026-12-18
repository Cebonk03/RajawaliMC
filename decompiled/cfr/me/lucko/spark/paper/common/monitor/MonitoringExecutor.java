/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.monitor;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import me.lucko.spark.paper.common.util.SparkThreadFactory;

public final class MonitoringExecutor
extends Enum<MonitoringExecutor> {
    public static final ScheduledExecutorService INSTANCE;
    private static final /* synthetic */ MonitoringExecutor[] $VALUES;

    public static MonitoringExecutor[] values() {
        return (MonitoringExecutor[])$VALUES.clone();
    }

    public static MonitoringExecutor valueOf(String name) {
        return Enum.valueOf(MonitoringExecutor.class, name);
    }

    private static /* synthetic */ MonitoringExecutor[] $values() {
        return new MonitoringExecutor[0];
    }

    static {
        $VALUES = MonitoringExecutor.$values();
        INSTANCE = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = Executors.defaultThreadFactory().newThread(r);
            thread.setName("spark-monitoring-thread");
            thread.setUncaughtExceptionHandler(SparkThreadFactory.EXCEPTION_HANDLER);
            thread.setDaemon(true);
            return thread;
        });
    }
}

