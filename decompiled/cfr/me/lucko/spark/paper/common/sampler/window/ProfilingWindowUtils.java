/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.sampler.window;

import java.util.function.IntPredicate;

public final class ProfilingWindowUtils
extends Enum<ProfilingWindowUtils> {
    public static final int WINDOW_SIZE_SECONDS = 60;
    public static final int HISTORY_SIZE;
    private static final /* synthetic */ ProfilingWindowUtils[] $VALUES;

    public static ProfilingWindowUtils[] values() {
        return (ProfilingWindowUtils[])$VALUES.clone();
    }

    public static ProfilingWindowUtils valueOf(String name) {
        return Enum.valueOf(ProfilingWindowUtils.class, name);
    }

    public static int unixMillisToWindow(long time) {
        return (int)(time / 60000L);
    }

    public static int windowNow() {
        return ProfilingWindowUtils.unixMillisToWindow(System.currentTimeMillis());
    }

    public static IntPredicate keepHistoryBefore(int currentWindow) {
        return window -> window < currentWindow - HISTORY_SIZE;
    }

    private static /* synthetic */ ProfilingWindowUtils[] $values() {
        return new ProfilingWindowUtils[0];
    }

    static {
        $VALUES = ProfilingWindowUtils.$values();
        HISTORY_SIZE = Integer.getInteger("spark.continuousProfilingHistorySize", 60);
    }
}

