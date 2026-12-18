// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public final class NullTimingHandler implements Timing
{
    public static final Timing NULL;
    
    @NotNull
    @Override
    public Timing startTiming() {
        return this;
    }
    
    @Override
    public void stopTiming() {
    }
    
    @NotNull
    @Override
    public Timing startTimingIfSync() {
        return this;
    }
    
    @Override
    public void stopTimingIfSync() {
    }
    
    @Override
    public void abort() {
    }
    
    @Nullable
    @Override
    public TimingHandler getTimingHandler() {
        return null;
    }
    
    @Override
    public void close() {
    }
    
    static {
        NULL = new NullTimingHandler();
    }
}
