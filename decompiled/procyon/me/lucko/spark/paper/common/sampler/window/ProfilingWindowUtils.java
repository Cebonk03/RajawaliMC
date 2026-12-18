// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.sampler.window;

import java.util.function.IntPredicate;

public enum ProfilingWindowUtils
{
    public static final int WINDOW_SIZE_SECONDS = 60;
    public static final int HISTORY_SIZE;
    
    public static int unixMillisToWindow(final long time) {
        return (int)(time / 60000L);
    }
    
    public static int windowNow() {
        return unixMillisToWindow(System.currentTimeMillis());
    }
    
    public static IntPredicate keepHistoryBefore(final int currentWindow) {
        return window -> window < currentWindow - ProfilingWindowUtils.HISTORY_SIZE;
    }
    
    static {
        HISTORY_SIZE = Integer.getInteger("spark.continuousProfilingHistorySize", 60);
    }
}
