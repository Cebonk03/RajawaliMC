// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public interface Timing extends AutoCloseable
{
    @NotNull
    Timing startTiming();
    
    void stopTiming();
    
    @NotNull
    Timing startTimingIfSync();
    
    void stopTimingIfSync();
    
    @Deprecated
    void abort();
    
    @Nullable
    TimingHandler getTimingHandler();
    
    void close();
}
