/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.monitor;

import java.util.concurrent.ThreadFactory;
import me.lucko.spark.paper.common.monitor.MonitoringExecutor;

final class MonitoringExecutor$$Lambda
implements ThreadFactory {
    private static transient /* synthetic */ String joBhfHOgaC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private MonitoringExecutor$$Lambda() {
    }

    @Override
    public Thread newThread(Runnable runnable) {
        return MonitoringExecutor.lambda$static$0(runnable);
    }
}

