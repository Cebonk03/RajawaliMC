/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread;

import com.universeprojects.util.thread.Threads;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

final class Threads$$Lambda
implements RejectedExecutionHandler {
    private static transient /* synthetic */ String YyTiSUussI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Threads$$Lambda() {
    }

    @Override
    public void rejectedExecution(Runnable runnable, ThreadPoolExecutor threadPoolExecutor) {
        Threads.lambda$static$1(runnable, threadPoolExecutor);
    }
}

