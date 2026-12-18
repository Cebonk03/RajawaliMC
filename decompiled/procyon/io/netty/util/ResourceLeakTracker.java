// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util;

import org.jetbrains.annotations.Nullable;

public interface ResourceLeakTracker<T>
{
    void record();
    
    void record(final Object p0);
    
    boolean close(final T p0);
    
    @Nullable
    default Throwable getCloseStackTraceIfAny() {
        return null;
    }
}
