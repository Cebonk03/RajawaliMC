/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import net.minecraft.util.Util;

final class Util$$Lambda
implements Thread.UncaughtExceptionHandler {
    private static transient /* synthetic */ String GPmgzPjvli = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Util$$Lambda() {
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        Util.onThreadException(thread, throwable);
    }
}

