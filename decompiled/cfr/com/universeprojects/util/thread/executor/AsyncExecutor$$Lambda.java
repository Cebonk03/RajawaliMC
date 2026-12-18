/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.thread.executor;

import net.minecraft.util.Util;

final class AsyncExecutor$$Lambda
implements Thread.UncaughtExceptionHandler {
    private static transient /* synthetic */ String TFteRukOyE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AsyncExecutor$$Lambda() {
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        Util.onThreadException(thread, throwable);
    }
}

