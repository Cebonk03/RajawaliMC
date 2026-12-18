// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.metrics.profiling;

import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfilerFiller;

public class InactiveMetricsRecorder implements MetricsRecorder
{
    public static final MetricsRecorder INSTANCE;
    
    @Override
    public void end() {
    }
    
    @Override
    public void cancel() {
    }
    
    @Override
    public void startTick() {
    }
    
    @Override
    public boolean isRecording() {
        return false;
    }
    
    @Override
    public ProfilerFiller getProfiler() {
        return InactiveProfiler.INSTANCE;
    }
    
    @Override
    public void endTick() {
    }
    
    static {
        INSTANCE = new InactiveMetricsRecorder();
    }
}
